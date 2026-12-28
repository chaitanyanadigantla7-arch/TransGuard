package com.example.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiChatMessage
import com.example.ai.AiDiagnosisState
import com.example.ai.TransGuardAiAssistant
import com.example.data.AlertLogEntity
import com.example.data.AppLanguage
import com.example.data.BlastAssessment
import com.example.data.BlastRiskEngine
import com.example.data.ConnectionStatus
import com.example.data.ContactSeverityFilter
import com.example.data.EmergencyContactEntity
import com.example.data.Esp32LinkStats
import com.example.data.Esp32PayloadParser
import com.example.data.Esp32Settings
import com.example.data.LinkProtocol
import com.example.data.ParsedTelemetry
import com.example.data.RiskLevel
import com.example.data.SettingsStore
import com.example.data.SmsDispatchStatus
import com.example.data.TelemetryReadingEntity
import com.example.data.TransGuardDatabase
import com.example.network.Esp32Client
import com.example.network.Esp32Event
import com.example.sms.SmsDispatcher
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

data class DashboardSnapshot(
    val latestTelemetry: ParsedTelemetry? = null,
    val latestAssessment: BlastAssessment? = null,
    val isMonitoring: Boolean = false,
    val linkStats: Esp32LinkStats = Esp32LinkStats(),
    val hasSmsPermission: Boolean = false,
    val hasNotificationPermission: Boolean = false,
)

class TransGuardViewModel(application: Application) : AndroidViewModel(application) {
    private val db = TransGuardDatabase.getInstance(application)
    private val contactDao = db.contactDao()
    private val alertLogDao = db.alertLogDao()
    private val telemetryDao = db.telemetryDao()
    private val settingsStore = SettingsStore(application)
    private val esp32Client = Esp32Client()
    private val smsDispatcher = SmsDispatcher(application)
    private val aiAssistant by lazy { TransGuardAiAssistant() }

    val settings: StateFlow<Esp32Settings> = settingsStore.settingsFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, Esp32Settings(),
    )

    val themeMode: StateFlow<ThemeMode> = settingsStore.themeModeFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, ThemeMode.DARK,
    )

    val language: StateFlow<AppLanguage> = settingsStore.languageFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, AppLanguage.ENGLISH,
    )

    val disclaimerAccepted: StateFlow<Boolean?> = settingsStore.disclaimerAcceptedFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, null,
    )

    private val _aiDiagnosisState = MutableStateFlow<AiDiagnosisState>(AiDiagnosisState.Idle)
    val aiDiagnosisState: StateFlow<AiDiagnosisState> = _aiDiagnosisState.asStateFlow()

    private val _aiChatMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val aiChatMessages: StateFlow<List<AiChatMessage>> = _aiChatMessages.asStateFlow()

    private val _isAiChatBusy = MutableStateFlow(false)
    val isAiChatBusy: StateFlow<Boolean> = _isAiChatBusy.asStateFlow()

    val contacts: StateFlow<List<EmergencyContactEntity>> = contactDao.observeAll().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList(),
    )

    val alertLogs: StateFlow<List<AlertLogEntity>> = alertLogDao.observeRecent().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList(),
    )

    val recentReadings: StateFlow<List<TelemetryReadingEntity>> = telemetryDao.observeRecent().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList(),
    )

    private val _dashboard = MutableStateFlow(
        DashboardSnapshot(
            hasSmsPermission = smsDispatcher.hasSmsPermission(),
            hasNotificationPermission = smsDispatcher.hasNotificationPermission(),
        ),
    )
    val dashboard: StateFlow<DashboardSnapshot> = _dashboard.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private var httpJob: Job? = null
    private var udpJob: Job? = null
    private var lastAutoSmsTimeMs: Long = 0L

    init {
        smsDispatcher.ensureNotificationChannel()
    }

    fun refreshPermissions() {
        _dashboard.update {
            it.copy(
                hasSmsPermission = smsDispatcher.hasSmsPermission(),
                hasNotificationPermission = smsDispatcher.hasNotificationPermission(),
            )
        }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { settingsStore.setLanguage(lang) }
    }

    fun toggleLanguage() {
        val next = if (language.value == AppLanguage.ENGLISH) AppLanguage.TELUGU else AppLanguage.ENGLISH
        setLanguage(next)
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsStore.setThemeMode(mode) }
    }

    fun acceptDisclaimer() {
        viewModelScope.launch { settingsStore.setDisclaimerAccepted(true) }
    }

    fun runAiDiagnosis() {
        val telemetry = _dashboard.value.latestTelemetry ?: return
        val assessment = _dashboard.value.latestAssessment
        val lang = language.value
        viewModelScope.launch {
            _aiDiagnosisState.value = AiDiagnosisState.Loading
            try {
                val report = aiAssistant.diagnoseTransformer(telemetry, assessment, lang)
                _aiDiagnosisState.value = AiDiagnosisState.Success(report)
            } catch (e: TimeoutCancellationException) {
                Log.e("TransGuardVM", "AI diagnosis timed out", e)
                _aiDiagnosisState.value = AiDiagnosisState.Error(
                    if (lang == AppLanguage.TELUGU) "AI విశ్లేషణ సమయం మించిపోయింది. దయచేసి మళ్లీ ప్రయత్నించండి." else "AI diagnosis timed out. Please try again.",
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("TransGuardVM", "AI diagnosis failed", e)
                _aiDiagnosisState.value = AiDiagnosisState.Error(
                    e.localizedMessage ?: "AI analysis failed. Check internet connection.",
                )
            }
        }
    }

    fun sendAiQuestion(question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || _isAiChatBusy.value) return
        val lang = language.value
        val previousHistory = _aiChatMessages.value
        val userMsg = AiChatMessage(isUser = true, text = trimmed)
        val placeholderId = System.nanoTime() + 1
        val assistantPlaceholder = AiChatMessage(
            id = placeholderId,
            isUser = false,
            text = "",
            isStreaming = true,
        )
        _aiChatMessages.value = previousHistory + userMsg + assistantPlaceholder
        _isAiChatBusy.value = true

        viewModelScope.launch {
            try {
                val full = aiAssistant.streamChatReply(
                    history = previousHistory,
                    userQuestion = trimmed,
                    telemetryContext = _dashboard.value.latestTelemetry,
                    assessment = _dashboard.value.latestAssessment,
                    language = lang,
                    onPartialText = { partial ->
                        _aiChatMessages.update { list ->
                            list.map { if (it.id == placeholderId) it.copy(text = partial, isStreaming = true) else it }
                        }
                    },
                )
                if (full.isBlank()) {
                    _aiChatMessages.update { list ->
                        list.map {
                            if (it.id == placeholderId) {
                                it.copy(text = "Model returned an empty response.", isStreaming = false, isError = true)
                            } else it
                        }
                    }
                } else {
                    _aiChatMessages.update { list ->
                        list.map { if (it.id == placeholderId) it.copy(text = full, isStreaming = false) else it }
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("TransGuardVM", "AI chat timed out", e)
                _aiChatMessages.update { list ->
                    list.map {
                        if (it.id == placeholderId) {
                            it.copy(
                                text = if (lang == AppLanguage.TELUGU) "సమాధానం రావడానికి సమయం మించిపోయింది. మళ్లీ ప్రయత్నించండి." else "Response timed out. Please try again.",
                                isStreaming = false,
                                isError = true,
                            )
                        } else it
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("TransGuardVM", "AI chat failed", e)
                _aiChatMessages.update { list ->
                    list.map {
                        if (it.id == placeholderId) {
                            it.copy(
                                text = e.localizedMessage ?: "AI request failed.",
                                isStreaming = false,
                                isError = true,
                            )
                        } else it
                    }
                }
            } finally {
                _isAiChatBusy.value = false
            }
        }
    }

    fun clearAiChat() {
        _aiChatMessages.value = emptyList()
    }

    fun sendCustomSmsDraft(draft: String) {
        val level = _dashboard.value.latestAssessment?.level ?: RiskLevel.WARNING
        dispatchManualSms(draft, level, logId = null)
    }

    fun saveSettings(updated: Esp32Settings, showToast: Boolean = true) {
        viewModelScope.launch {
            settingsStore.saveSettings(updated)
            if (showToast) {
                val msg = if (language.value == AppLanguage.TELUGU) {
                    "ESP32 సెట్టింగ్‌లు సేవ్ అయ్యాయి"
                } else {
                    "ESP32 settings saved"
                }
                _toastEvents.tryEmit(msg)
            }
        }
    }

    fun toggleMonitoring() {
        if (_dashboard.value.isMonitoring) stopMonitoring() else startMonitoring()
    }

    fun startMonitoring() {
        stopMonitoring(silent = true)
        val cfg = settings.value
        _dashboard.update {
            it.copy(
                isMonitoring = true,
                linkStats = it.linkStats.copy(
                    status = ConnectionStatus.CONNECTING,
                    lastError = null,
                ),
            )
        }

        if (cfg.protocol == LinkProtocol.HTTP_POLL || cfg.protocol == LinkProtocol.DUAL) {
            httpJob = viewModelScope.launch {
                esp32Client.pollHttp(cfg.httpUrl, cfg.pollIntervalSec).collect { event ->
                    handleEspEvent(event, cfg.protocol)
                }
            }
        }

        if (cfg.protocol == LinkProtocol.UDP_LISTEN || cfg.protocol == LinkProtocol.DUAL) {
            udpJob = viewModelScope.launch {
                esp32Client.listenUdp(cfg.udpPort).collect { event ->
                    handleEspEvent(event, cfg.protocol)
                }
            }
        }
    }

    fun stopMonitoring(silent: Boolean = false) {
        httpJob?.cancel()
        httpJob = null
        udpJob?.cancel()
        udpJob = null
        _dashboard.update {
            it.copy(
                isMonitoring = false,
                linkStats = it.linkStats.copy(
                    status = ConnectionStatus.OFFLINE,
                ),
            )
        }
        if (!silent) {
            _toastEvents.tryEmit(
                if (language.value == AppLanguage.TELUGU) "ESP32 లింక్ ఆపబడింది" else "ESP32 link stopped",
            )
        }
    }

    fun pingOnce() {
        val cfg = settings.value
        viewModelScope.launch {
            _dashboard.update {
                it.copy(linkStats = it.linkStats.copy(status = ConnectionStatus.CONNECTING))
            }
            val event = esp32Client.pingOnce(cfg.httpUrl)
            handleEspEvent(event, LinkProtocol.HTTP_POLL)
        }
    }

    private suspend fun handleEspEvent(event: Esp32Event, protocol: LinkProtocol) {
        when (event) {
            is Esp32Event.Payload -> {
                val activeStatus = when (protocol) {
                    LinkProtocol.HTTP_POLL -> ConnectionStatus.LIVE_HTTP
                    LinkProtocol.UDP_LISTEN -> ConnectionStatus.UDP_LISTENING
                    LinkProtocol.DUAL -> ConnectionStatus.DUAL_ACTIVE
                }
                _dashboard.update { snap ->
                    snap.copy(
                        linkStats = snap.linkStats.copy(
                            status = activeStatus,
                            packetsReceived = snap.linkStats.packetsReceived + 1,
                            lastPacketTimeMs = System.currentTimeMillis(),
                            lastLatencyMs = event.latencyMs,
                            lastSource = event.source,
                            lastError = null,
                            lastRawPayload = event.raw.take(1500),
                        ),
                    )
                }
                processRawPayload(event.raw, isTestPacket = false, sourceLabel = event.source)
            }

            is Esp32Event.Error -> {
                _dashboard.update { snap ->
                    snap.copy(
                        linkStats = snap.linkStats.copy(
                            status = ConnectionStatus.ERROR,
                            failedAttempts = snap.linkStats.failedAttempts + 1,
                            lastError = event.message,
                            lastSource = event.source,
                        ),
                    )
                }
            }

            is Esp32Event.StatusMessage -> {
                _dashboard.update { snap ->
                    snap.copy(
                        linkStats = snap.linkStats.copy(
                            status = if (protocol == LinkProtocol.DUAL) {
                                ConnectionStatus.DUAL_ACTIVE
                            } else {
                                ConnectionStatus.UDP_LISTENING
                            },
                            lastSource = event.message,
                            lastError = null,
                        ),
                    )
                }
            }
        }
    }

    fun injectCustomPayload(raw: String, isTestPacket: Boolean = true) {
        viewModelScope.launch {
            val ok = processRawPayload(raw, isTestPacket = isTestPacket, sourceLabel = if (isTestPacket) "TEST" else "MANUAL")
            if (!ok) {
                _toastEvents.tryEmit(
                    if (language.value == AppLanguage.TELUGU) "డేటా చదవలేకపోయాము. JSON తనిఖీ చేయండి." else "Could not parse payload. Check JSON format.",
                )
            }
        }
    }

    fun injectPresetTest(level: RiskLevel) {
        val node = settings.value.nodeId
        val payload = when (level) {
            RiskLevel.CRITICAL -> """
                {"id":"$node","oil_temp":103.8,"winding_temp":118.5,"gas":742,"current":114.6,"oil_level":18,"vibration":5.1,"humidity":74,"voltage":251.4,"lat":17.385044,"lng":78.486671,"alt":505,"sats":10,"msg":"CRITICAL OVERHEAT & FLAMMABLE GAS SPIKE - BLAST RISK IMMINENT","test":true}
            """.trimIndent()
            RiskLevel.WARNING -> """
                {"id":"$node","oil_temp":82.4,"winding_temp":96.1,"gas":385,"current":88.2,"oil_level":34,"vibration":2.9,"humidity":61,"voltage":241.0,"lat":17.385044,"lng":78.486671,"alt":505,"sats":9,"msg":"Transformer oil temperature and gas approaching threshold","test":true}
            """.trimIndent()
            else -> """
                {"id":"$node","oil_temp":54.2,"winding_temp":66.8,"gas":112,"current":46.5,"oil_level":86,"vibration":0.6,"humidity":48,"voltage":230.2,"lat":17.385044,"lng":78.486671,"alt":505,"sats":11,"msg":"Transformer operating within normal thermal range","test":true}
            """.trimIndent()
        }
        injectCustomPayload(payload, isTestPacket = true)
    }

    private suspend fun processRawPayload(
        raw: String,
        isTestPacket: Boolean,
        sourceLabel: String,
    ): Boolean {
        val cfg = settings.value
        val parsed = Esp32PayloadParser.parse(raw, cfg.nodeId, isTestPacket) ?: return false
        val previous = recentReadings.value.firstOrNull { !it.isTestPacket }
        val lang = language.value
        val assessment = BlastRiskEngine.assess(parsed, previous, cfg.thresholds, lang)

        _dashboard.update { snap ->
            snap.copy(
                latestTelemetry = parsed,
                latestAssessment = assessment,
                linkStats = if (isTestPacket) {
                    snap.linkStats.copy(
                        lastPacketTimeMs = System.currentTimeMillis(),
                        lastSource = sourceLabel,
                        lastRawPayload = raw,
                    )
                } else {
                    snap.linkStats
                },
            )
        }

        // Persist telemetry reading
        telemetryDao.insert(
            TelemetryReadingEntity(
                timestamp = parsed.timestamp,
                nodeId = parsed.nodeId,
                oilTemp = parsed.oilTemp,
                windingTemp = parsed.windingTemp,
                gasPpm = parsed.gasPpm,
                loadCurrent = parsed.loadCurrent,
                oilLevelPct = parsed.oilLevelPct,
                vibrationG = parsed.vibrationG,
                humidityPct = parsed.humidityPct,
                voltageV = parsed.voltageV,
                latitude = parsed.latitude,
                longitude = parsed.longitude,
                altitudeM = parsed.altitudeM,
                satellites = parsed.satellites,
                riskScore = assessment.score,
                riskLevel = assessment.level.name,
                espMessage = parsed.espMessage,
                rawPayload = raw.take(1500),
                isTestPacket = parsed.isTestPacket,
            ),
        )
        telemetryDao.pruneOld()

        val shouldLogAlert =
            assessment.level == RiskLevel.WARNING ||
                assessment.level == RiskLevel.CRITICAL ||
                !parsed.espMessage.isNullOrBlank() ||
                parsed.isTestPacket

        if (shouldLogAlert) {
            val smsBody = BlastRiskEngine.buildSmsBody(parsed, assessment, lang)
            val titlePrefix = if (parsed.isTestPacket) "[TEST] " else ""
            val title = when (assessment.level) {
                RiskLevel.CRITICAL -> if (lang == AppLanguage.TELUGU) "${titlePrefix}పేలుడు ప్రమాద హెచ్చరిక • ${assessment.score}%" else "${titlePrefix}Blast Hazard Alert • ${assessment.score}%"
                RiskLevel.WARNING -> if (lang == AppLanguage.TELUGU) "${titlePrefix}అధిక ఉష్ణోగ్రత/వాయువు • ${assessment.score}%" else "${titlePrefix}Thermal / Gas Warning • ${assessment.score}%"
                RiskLevel.ELEVATED -> if (lang == AppLanguage.TELUGU) "${titlePrefix}పెరిగిన రీడింగ్ • ${assessment.score}%" else "${titlePrefix}Elevated Telemetry • ${assessment.score}%"
                else -> if (lang == AppLanguage.TELUGU) "${titlePrefix}ESP32 సందేశం • ${parsed.nodeId}" else "${titlePrefix}ESP32 Message • ${parsed.nodeId}"
            }

            var smsStatus = SmsDispatchStatus.NONE
            var recipientsCount = 0
            var recipientsSummary = "—"

            val shouldTriggerAutoSms =
                cfg.autoSmsEnabled &&
                    !parsed.isTestPacket &&
                    (
                        assessment.level == RiskLevel.CRITICAL ||
                            (cfg.autoSmsOnWarning && assessment.level == RiskLevel.WARNING)
                        ) &&
                    (System.currentTimeMillis() - lastAutoSmsTimeMs) >= cfg.smsCooldownSec * 1000L

            if (shouldTriggerAutoSms) {
                val eligibleContacts = contactDao.getEnabledOnce().filter {
                    ContactSeverityFilter.fromString(it.severityFilter).matches(assessment.level)
                }
                val result = smsDispatcher.sendAutomatedSms(eligibleContacts, smsBody)
                smsStatus = result.status
                recipientsCount = result.sentCount
                recipientsSummary = result.recipientsSummary
                if (result.status == SmsDispatchStatus.AUTO_SENT) {
                    lastAutoSmsTimeMs = System.currentTimeMillis()
                    contactDao.markAlerted(eligibleContacts.map { it.id }, lastAutoSmsTimeMs)
                }
            }

            alertLogDao.insert(
                AlertLogEntity(
                    timestamp = parsed.timestamp,
                    nodeId = parsed.nodeId,
                    severity = assessment.level.name,
                    riskScore = assessment.score,
                    title = title,
                    message = smsBody,
                    rawPayload = raw.take(1500),
                    latitude = parsed.latitude,
                    longitude = parsed.longitude,
                    oilTemp = parsed.oilTemp,
                    gasPpm = parsed.gasPpm,
                    loadCurrent = parsed.loadCurrent,
                    smsStatus = smsStatus.name,
                    recipientsCount = recipientsCount,
                    recipientsSummary = recipientsSummary,
                    isTestPacket = parsed.isTestPacket,
                ),
            )

            if (cfg.notificationsEnabled && (assessment.level == RiskLevel.CRITICAL || assessment.level == RiskLevel.WARNING)) {
                smsDispatcher.showAlertNotification(
                    title = title,
                    body = assessment.formattedSummary,
                    notificationId = (parsed.timestamp % 100000).toInt(),
                )
            }
        }
        return true
    }

    fun broadcastCurrentAlertSms() {
        val snap = _dashboard.value
        val telemetry = snap.latestTelemetry ?: run {
            _toastEvents.tryEmit(
                if (language.value == AppLanguage.TELUGU) "ముందుగా ESP32 డేటా అందుకోండి" else "No telemetry received yet",
            )
            return
        }
        val assessment = snap.latestAssessment ?: BlastAssessment(
            0, RiskLevel.NORMAL, emptyList(), null, "",
        )
        val body = BlastRiskEngine.buildSmsBody(telemetry, assessment, language.value)
        dispatchManualSms(body, assessment.level, logId = null)
    }

    fun resendAlertSms(log: AlertLogEntity) {
        val level = RiskLevel.fromString(log.severity)
        dispatchManualSms(log.message, level, logId = log.id)
    }

    fun sendTestSmsToContact(contact: EmergencyContactEntity) {
        val lang = language.value
        val node = settings.value.nodeId
        val snap = _dashboard.value.latestTelemetry
        val gpsPart = if (snap?.hasGps == true) {
            val lat = String.format(Locale.US, "%.6f", snap.latitude)
            val lng = String.format(Locale.US, "%.6f", snap.longitude)
            "\nGPS: $lat, $lng\nhttps://maps.google.com/?q=$lat,$lng"
        } else {
            ""
        }
        val msg = if (lang == AppLanguage.TELUGU) {
            "[TEST] TransGuard పరీక్ష SMS: $node అలర్ట్ కాంటాక్ట్ (${contact.name}) విజయవంతంగా కనెక్ట్ చేయబడింది.$gpsPart"
        } else {
            "[TEST] TransGuard verification SMS: ${contact.name} is configured for $node heat & blast alerts.$gpsPart"
        }
        viewModelScope.launch {
            if (smsDispatcher.hasSmsPermission()) {
                val res = withContext(Dispatchers.IO) {
                    smsDispatcher.sendAutomatedSms(listOf(contact), msg)
                }
                if (res.status == SmsDispatchStatus.AUTO_SENT) {
                    contactDao.markAlerted(listOf(contact.id), System.currentTimeMillis())
                    _toastEvents.tryEmit(
                        if (lang == AppLanguage.TELUGU) "${contact.name} కు టెస్ట్ SMS పంపబడింది" else "Test SMS sent to ${contact.name}",
                    )
                } else {
                    smsDispatcher.openSmsComposer(listOf(contact.phoneNumber), msg)
                }
            } else {
                smsDispatcher.openSmsComposer(listOf(contact.phoneNumber), msg)
            }
        }
    }

    private fun dispatchManualSms(message: String, level: RiskLevel, logId: Long?) {
        val lang = language.value
        viewModelScope.launch {
            val enabled = contactDao.getEnabledOnce()
            if (enabled.isEmpty()) {
                _toastEvents.tryEmit(
                    if (lang == AppLanguage.TELUGU) "ముందుగా కనీసం ఒక SMS కాంటాక్ట్ జోడించండి" else "Add at least one active SMS contact first",
                )
                return@launch
            }
            val matched = enabled.filter {
                ContactSeverityFilter.fromString(it.severityFilter).matches(level)
            }.ifEmpty { enabled }

            if (smsDispatcher.hasSmsPermission()) {
                val res = withContext(Dispatchers.IO) {
                    smsDispatcher.sendAutomatedSms(matched, message)
                }
                if (logId != null) {
                    alertLogDao.updateSmsOutcome(logId, res.status.name, res.sentCount, res.recipientsSummary)
                }
                if (res.status == SmsDispatchStatus.AUTO_SENT) {
                    contactDao.markAlerted(matched.map { it.id }, System.currentTimeMillis())
                    _toastEvents.tryEmit(
                        if (lang == AppLanguage.TELUGU) "${res.sentCount} కాంటాక్ట్‌లకు SMS పంపబడింది" else "SMS sent to ${res.sentCount} contact(s)",
                    )
                } else {
                    smsDispatcher.openSmsComposer(matched.map { it.phoneNumber }, message)
                    if (logId != null) {
                        alertLogDao.updateSmsOutcome(
                            logId,
                            SmsDispatchStatus.COMPOSER_OPENED.name,
                            matched.size,
                            matched.joinToString(", ") { it.name },
                        )
                    }
                }
            } else {
                val opened = smsDispatcher.openSmsComposer(matched.map { it.phoneNumber }, message)
                if (opened && logId != null) {
                    alertLogDao.updateSmsOutcome(
                        logId,
                        SmsDispatchStatus.COMPOSER_OPENED.name,
                        matched.size,
                        matched.joinToString(", ") { it.name },
                    )
                }
                if (!opened) {
                    _toastEvents.tryEmit(
                        if (lang == AppLanguage.TELUGU) "SMS యాప్ అందుబాటులో లేదు" else "No SMS app found on this device",
                    )
                }
            }
        }
    }

    fun addOrUpdateContact(
        existingId: Long?,
        name: String,
        phone: String,
        role: String,
        severityFilter: ContactSeverityFilter,
    ) {
        val cleanName = name.trim()
        val cleanPhone = phone.trim()
        if (cleanName.isEmpty() || cleanPhone.isEmpty()) return
        viewModelScope.launch {
            if (existingId != null && existingId > 0) {
                val current = contacts.value.firstOrNull { it.id == existingId }
                contactDao.update(
                    EmergencyContactEntity(
                        id = existingId,
                        name = cleanName,
                        phoneNumber = cleanPhone,
                        role = role.ifBlank { "Engineer" },
                        severityFilter = severityFilter.name,
                        isEnabled = current?.isEnabled ?: true,
                        createdAt = current?.createdAt ?: System.currentTimeMillis(),
                        lastAlertedAt = current?.lastAlertedAt,
                    ),
                )
            } else {
                contactDao.insert(
                    EmergencyContactEntity(
                        name = cleanName,
                        phoneNumber = cleanPhone,
                        role = role.ifBlank { "Engineer" },
                        severityFilter = severityFilter.name,
                        isEnabled = true,
                    ),
                )
            }
        }
    }

    fun setContactEnabled(contact: EmergencyContactEntity, enabled: Boolean) {
        viewModelScope.launch { contactDao.setEnabled(contact.id, enabled) }
    }

    fun deleteContact(contact: EmergencyContactEntity) {
        viewModelScope.launch { contactDao.delete(contact) }
    }

    fun clearAllLogs() {
        viewModelScope.launch {
            alertLogDao.clearAll()
            _toastEvents.tryEmit(
                if (language.value == AppLanguage.TELUGU) "హెచ్చరిక లాగ్‌లు తొలగించబడ్డాయి" else "Alert logs cleared",
            )
        }
    }

    fun openMaps(latitude: Double, longitude: Double, label: String) {
        val ok = smsDispatcher.openMaps(latitude, longitude, label)
        if (!ok) {
            _toastEvents.tryEmit(
                if (language.value == AppLanguage.TELUGU) "మ్యాప్స్ యాప్ తెరవలేకపోయాము" else "Unable to open maps app",
            )
        }
    }

    fun copyToClipboard(label: String, text: String, toastMessage: String) {
        val clipboard = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        _toastEvents.tryEmit(toastMessage)
    }

    fun resolvePickedContact(uri: Uri, onResult: (name: String, phone: String) -> Unit) {
        viewModelScope.launch {
            val pair = withContext(Dispatchers.IO) {
                val resolver = getApplication<Application>().contentResolver
                var name = ""
                var phone = ""
                var contactId: String? = null
                resolver.query(uri, arrayOf(ContactsContract.Contacts._ID, ContactsContract.Contacts.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        contactId = cursor.getString(0)
                        name = cursor.getString(1).orEmpty()
                    }
                }
                if (contactId != null) {
                    resolver.query(
                        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                        arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                        "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                        arrayOf(contactId),
                        null,
                    )?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            phone = cursor.getString(0).orEmpty()
                        }
                    }
                }
                name to phone
            }
            onResult(pair.first, pair.second)
        }
    }

    override fun onCleared() {
        super.onCleared()
        httpJob?.cancel()
        udpJob?.cancel()
    }
}
