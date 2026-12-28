(() => {
  const SAMPLE_JSON = `{
  "id": "TX-01",
  "oil_temp": 64.5,
  "winding_temp": 78.2,
  "gas": 145,
  "current": 58.4,
  "oil_level": 82,
  "vibration": 0.9,
  "humidity": 52,
  "voltage": 231.5,
  "lat": 17.385044,
  "lng": 78.486671,
  "sats": 9,
  "msg": "Transformer operating normally"
}`;

  const I18N = {
    en: {
      splashSub: "TRANSFORMER HEAT PREDICTOR",
      splashHint: "Tap anywhere to skip",
      navMonitor: "Monitor",
      navAlerts: "Alerts",
      navContacts: "Contacts",
      navEsp32: "ESP32",
      subtitle: "Heat & Blast Prediction System",
      pingNow: "Ping",
      startLink: "Start Link",
      stopLink: "Stop Link",
      kpiContacts: "SMS Contacts",
      kpiAlerts: "Alerts Logged",
      kpiPackets: "Packets Rx",
      blastRiskIndex: "Blast Risk Index",
      broadcastSms: "Broadcast SMS",
      copySms: "Copy",
      gpsTitle: "Transformer GPS Fix",
      gpsNoFix: "No GPS coordinates received yet",
      openMaps: "Open in Maps",
      copyGps: "Copy GPS",
      latestEspMsg: "Latest ESP32 Message",
      liveSensors: "Multi-Parameter Sensors",
      filterAll: "All",
      filterCritical: "Critical",
      filterWarning: "Warning",
      clearLogs: "Clear",
      contactsHint: "Add engineers or safety officers to receive SMS alerts containing transformer readings and GPS links.",
      addContact: "+ Add Contact",
      contactName: "Full Name",
      contactPhone: "Phone Number",
      contactRole: "Role / Designation",
      notifyOn: "Notify On",
      filterCritOnly: "Critical Only",
      filterWarnCrit: "Warn + Crit",
      filterAllAlerts: "All Alerts",
      save: "Save",
      cancel: "Cancel",
      languageTitle: "Language / భాష",
      espConfigTitle: "ESP32 Wi-Fi Connection",
      protocolLabel: "Protocol",
      nodeIdLabel: "Transformer Node ID",
      endpointLabel: "ESP32 Endpoint URL",
      pollIntervalLabel: "Poll Interval",
      saveConfig: "Save Config",
      corsTip: "Tip: Enable Access-Control-Allow-Origin: * on your ESP32 web server, or host this web folder directly on ESP32 LittleFS/SPIFFS.",
      payloadGuide: "ESP32 JSON Payload Format",
      copyJson: "Copy JSON",
      testerTitle: "Diagnostic Packet Tester",
      testerSub: "Clearly tagged test packets verify gauges, GPS links, and SMS templates before connecting live hardware.",
      riskNormal: "Normal",
      riskWarning: "Warning",
      riskCritical: "Critical",
      processPayload: "Parse & Process",
      toggleTheme: "Switch Theme",
      privacyLink: "Safety & Privacy",
      safetyTitle: "Safety & Privacy Notice",
      safety1Title: "Assistive Safety Tool:",
      safety1Body: "TransGuard assists with ESP32 transformer monitoring and SMS alerts, but does not replace certified utility protection relays or emergency services.",
      safety2Title: "Local Browser Storage:",
      safety2Body: "Contacts, alert logs, and ESP32 settings are stored locally in your browser (localStorage). No tracking or ads are included.",
      safety3Title: "SMS Alerts:",
      safety3Body: "On mobile devices, broadcast buttons launch your SMS app pre-filled with GPS links. On desktop, you can copy formatted alert messages instantly.",
      safetyAccept: "I Understand & Continue",
      noAlerts: "No alerts recorded yet.",
      noContacts: "No emergency contacts yet. Click + Add Contact to configure SMS recipients.",
      copied: "Copied to clipboard",
      saved: "Settings saved",
      oilTemp: "Oil Temp",
      windingTemp: "Winding Temp",
      gasLevel: "Gas / Smoke",
      loadCurrent: "Load Current",
      oilLevel: "Oil Level",
      vibration: "Vibration",
      humidity: "Humidity",
      lineVoltage: "Line Voltage",
      standby: "STANDBY",
      normal: "NORMAL",
      elevated: "ELEVATED",
      warning: "WARNING",
      critical: "CRITICAL",
      offline: "OFFLINE",
      live: "LIVE LINK",
      error: "LINK ERROR",
      connecting: "CONNECTING",
    },
    te: {
      splashSub: "ట్రాన్స్‌ఫార్మర్ ఉష్ణోగ్రత & పేలుడు అంచనా వ్యవస్థ",
      splashHint: "కొనసాగడానికి ఎక్కడైనా నొక్కండి",
      navMonitor: "మానిటర్",
      navAlerts: "హెచ్చరికలు",
      navContacts: "కాంటాక్ట్‌లు",
      navEsp32: "ESP32",
      subtitle: "ఉష్ణోగ్రత & పేలుడు అంచనా వ్యవస్థ",
      pingNow: "చెక్",
      startLink: "లింక్ ప్రారంభించు",
      stopLink: "లింక్ ఆపు",
      kpiContacts: "SMS కాంటాక్ట్‌లు",
      kpiAlerts: "హెచ్చరికలు",
      kpiPackets: "ప్యాకెట్లు",
      blastRiskIndex: "పేలుడు ప్రమాద సూచిక",
      broadcastSms: "అందరికీ SMS",
      copySms: "కాపీ",
      gpsTitle: "ట్రాన్స్‌ఫార్మర్ GPS లొకేషన్",
      gpsNoFix: "ESP32 నుండి ఇంకా GPS వివరాలు రాలేదు",
      openMaps: "మ్యాప్‌లో తెరువు",
      copyGps: "GPS కాపీ",
      latestEspMsg: "తాజా ESP32 సందేశం",
      liveSensors: "సెన్సార్ పారామీటర్లు",
      filterAll: "అన్నీ",
      filterCritical: "ప్రమాదం",
      filterWarning: "హెచ్చరిక",
      clearLogs: "క్లియర్",
      contactsHint: "ట్రాన్స్‌ఫార్మర్ రీడింగులు మరియు GPS లింక్‌తో SMS హెచ్చరికలు పొందడానికి ఇంజనీర్లు లేదా భద్రతా అధికారులను జోడించండి.",
      addContact: "+ కాంటాక్ట్ జోడించు",
      contactName: "పూర్తి పేరు",
      contactPhone: "ఫోన్ నంబర్",
      contactRole: "హోదా / బాధ్యత",
      notifyOn: "ఎప్పుడు పంపాలి",
      filterCritOnly: "ప్రమాదం మాత్రమే",
      filterWarnCrit: "హెచ్చరిక + ప్రమాదం",
      filterAllAlerts: "అన్ని అలర్ట్‌లు",
      save: "సేవ్",
      cancel: "రద్దు",
      languageTitle: "భాష / Language",
      espConfigTitle: "ESP32 Wi-Fi కనెక్షన్",
      protocolLabel: "ప్రోటోకాల్",
      nodeIdLabel: "ట్రాన్స్‌ఫార్మర్ ID",
      endpointLabel: "ESP32 URL",
      pollIntervalLabel: "పోలింగ్ సమయం",
      saveConfig: "సెట్టింగ్‌లు సేవ్",
      corsTip: "సూచన: మీ ESP32 వెబ్ సర్వర్‌లో CORS అనుమతించండి లేదా ఈ web ఫోల్డర్‌ను నేరుగా ESP32 పై హోస్ట్ చేయండి.",
      payloadGuide: "ESP32 JSON డేటా ఫార్మాట్",
      copyJson: "JSON కాపీ",
      testerTitle: "పరీక్ష ప్యాకెట్ టెస్టర్",
      testerSub: "హార్డ్‌వేర్ కనెక్ట్ చేసే ముందు గేజ్‌లు, GPS మరియు SMS పరీక్షించడానికి టెస్ట్ ప్యాకెట్ పంపండి.",
      riskNormal: "సాధారణం",
      riskWarning: "హెచ్చరిక",
      riskCritical: "ప్రమాదం",
      processPayload: "డేటా ప్రాసెస్ చేయి",
      toggleTheme: "థీమ్ మార్చు",
      privacyLink: "భద్రత & గోప్యత",
      safetyTitle: "భద్రతా & గోప్యతా సూచన",
      safety1Title: "సహాయక పర్యవేక్షణ సాధనం:",
      safety1Body: "TransGuard ధృవీకరించబడిన విద్యుత్ రక్షణ రిలేలకు లేదా అత్యవసర సేవలకు ప్రత్యామ్నాయం కాదు.",
      safety2Title: "లోకల్ బ్రౌజర్ నిల్వ:",
      safety2Body: "కాంటాక్ట్‌లు, హెచ్చరిక లాగ్‌లు మరియు సెట్టింగ్‌లు మీ బ్రౌజర్‌లోనే నిల్వ చేయబడతాయి.",
      safety3Title: "SMS హెచ్చరికలు:",
      safety3Body: "మొబైల్‌లో బ్రాడ్‌కాస్ట్ బటన్ మీ SMS యాప్‌ను GPS లింక్‌తో తెరుస్తుంది.",
      safetyAccept: "అర్థమైంది, ప్రారంభించండి",
      noAlerts: "ఇంకా హెచ్చరికలు లేవు.",
      noContacts: "ఇంకా కాంటాక్ట్‌లు లేవు. SMS పంపడానికి + కాంటాక్ట్ జోడించు నొక్కండి.",
      copied: "కాపీ చేయబడింది",
      saved: "సెట్టింగ్‌లు సేవ్ అయ్యాయి",
      oilTemp: "నూనె ఉష్ణోగ్రత",
      windingTemp: "వైండింగ్ వేడి",
      gasLevel: "వాయువు / పొగ",
      loadCurrent: "లోడ్ కరెంట్",
      oilLevel: "నూనె మట్టం",
      vibration: "కంపనం",
      humidity: "తేమ",
      lineVoltage: "లైన్ వోల్టేజ్",
      standby: "వేచి ఉంది",
      normal: "సాధారణం",
      elevated: "పెరిగింది",
      warning: "హెచ్చరిక",
      critical: "ప్రమాదం",
      offline: "ఆఫ్‌లైన్",
      live: "లైవ్ లింక్",
      error: "లింక్ లోపం",
      connecting: "కనెక్ట్ అవుతోంది",
    },
  };

  const STORAGE_KEY = "transguard_web_state_v1";
  const saved = JSON.parse(localStorage.getItem(STORAGE_KEY) || "{}");

  const state = {
    lang: saved.lang || "en",
    theme: saved.theme || "dark",
    safetyAccepted: !!saved.safetyAccepted,
    config: {
      protocol: "http",
      nodeId: "TX-01",
      endpoint: "http://192.168.4.1/data",
      pollIntervalSec: 3,
      ...(saved.config || {}),
    },
    contacts: saved.contacts || [],
    alerts: saved.alerts || [],
    history: [],
    latest: null,
    assessment: null,
    packetsRx: 0,
    linkStatus: "offline",
    alertFilter: "ALL",
    monitoring: false,
    pollTimer: null,
    ws: null,
  };

  const $ = (id) => document.getElementById(id);
  const persist = () => {
    localStorage.setItem(
      STORAGE_KEY,
      JSON.stringify({
        lang: state.lang,
        theme: state.theme,
        safetyAccepted: state.safetyAccepted,
        config: state.config,
        contacts: state.contacts,
        alerts: state.alerts.slice(0, 120),
      }),
    );
  };

  let toastTimer;
  function showToast(msg) {
    const el = $("toast");
    el.textContent = msg;
    el.classList.remove("hidden");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => el.classList.add("hidden"), 2500);
  }

  function t(key) {
    return (I18N[state.lang] && I18N[state.lang][key]) || I18N.en[key] || key;
  }

  function applyTranslations() {
    document.documentElement.lang = state.lang;
    document.documentElement.dataset.theme = state.theme;
    document.querySelectorAll("[data-i18n]").forEach((el) => {
      const k = el.getAttribute("data-i18n");
      if (k) el.textContent = t(k);
    });
    $("langToggle").textContent = state.lang === "en" ? "EN | తె" : "తె | EN";
    document.querySelectorAll(".lang-card").forEach((b) => {
      b.classList.toggle("active", b.dataset.lang === state.lang);
    });
    $("sidebarNodeTag").textContent = state.config.nodeId;
    $("gpsNodeLabel").textContent = state.latest?.nodeId || state.config.nodeId;
    $("toggleMonitorBtn").textContent = state.monitoring ? t("stopLink") : t("startLink");
    $("cfgStartBtn").textContent = state.monitoring ? t("stopLink") : t("startLink");
    $("linkPillText").textContent = t(state.linkStatus);
    renderDashboard();
    renderAlerts();
    renderContacts();
  }

  function parsePayload(raw, isTest = false) {
    const trimmed = String(raw || "").trim();
    if (!trimmed) return null;
    try {
      if (trimmed.startsWith("{")) {
        const j = JSON.parse(trimmed);
        const gps = j.gps || j.location || {};
        const num = (...keys) => {
          for (const k of keys) {
            if (j[k] !== undefined && j[k] !== null && j[k] !== "") {
              const v = parseFloat(j[k]);
              if (Number.isFinite(v)) return v;
            }
          }
          return null;
        };
        const dnum = (...keys) => {
          for (const k of keys) {
            const val = j[k] ?? gps[k];
            if (val !== undefined && val !== null && val !== "") {
              const v = parseFloat(val);
              if (Number.isFinite(v)) return v;
            }
          }
          return null;
        };
        return {
          ts: Date.now(),
          nodeId: j.id || j.node_id || state.config.nodeId,
          oilTemp: num("oil_temp", "temp", "temperature"),
          windingTemp: num("winding_temp", "winding", "hotspot"),
          gasPpm: num("gas", "gas_ppm", "smoke", "ppm", "mq2"),
          loadCurrent: num("current", "load_current", "load", "amp"),
          oilLevelPct: num("oil_level", "oilLevel", "level"),
          vibrationG: num("vibration", "vib", "g"),
          humidityPct: num("humidity", "hum", "rh"),
          voltageV: num("voltage", "volt", "v_line"),
          lat: dnum("lat", "latitude"),
          lng: dnum("lng", "lon", "longitude"),
          sats: dnum("sats", "satellites"),
          msg: j.msg || j.message || j.alert || "",
          isTest: isTest || !!j.test,
          raw: trimmed,
        };
      }
      // Key=value fallback
      const map = {};
      trimmed.split(/[,;\n]+/).forEach((part) => {
        const idx = part.indexOf("=") > 0 ? part.indexOf("=") : part.indexOf(":");
        if (idx > 0) {
          map[part.slice(0, idx).trim().toLowerCase()] = part.slice(idx + 1).trim();
        }
      });
      const n = (...ks) => {
        for (const k of ks) {
          if (map[k] !== undefined) {
            const v = parseFloat(map[k]);
            if (Number.isFinite(v)) return v;
          }
        }
        return null;
      };
      return {
        ts: Date.now(),
        nodeId: map.id || state.config.nodeId,
        oilTemp: n("oil_temp", "temp", "t"),
        windingTemp: n("winding_temp", "winding"),
        gasPpm: n("gas", "ppm", "smoke"),
        loadCurrent: n("current", "amp", "load"),
        oilLevelPct: n("oil_level", "level"),
        vibrationG: n("vibration", "vib"),
        humidityPct: n("humidity", "hum"),
        voltageV: n("voltage", "volt", "v"),
        lat: n("lat", "latitude"),
        lng: n("lng", "lon", "longitude"),
        sats: n("sats", "sat"),
        msg: map.msg || map.message || "",
        isTest,
        raw: trimmed,
      };
    } catch {
      return null;
    }
  }

  function assessRisk(d, prev) {
    let score = 0;
    const factors = [];
    const evalHigh = (val, warn, crit, weight, labelEn, labelTe, unit) => {
      if (val == null) return;
      let r = 0;
      if (val >= crit) r = Math.min(1, 0.85 + (val - crit) / (crit * 0.25));
      else if (val >= warn) r = 0.45 + 0.4 * ((val - warn) / Math.max(1, crit - warn));
      else r = 0.45 * Math.min(1, Math.max(0, val / warn));
      score += r * weight;
      const lbl = state.lang === "te" ? labelTe : labelEn;
      if (val >= crit) factors.push(`${lbl}: ${val.toFixed(1)}${unit} (CRIT)`);
      else if (val >= warn) factors.push(`${lbl}: ${val.toFixed(1)}${unit} (WARN)`);
    };

    evalHigh(d.oilTemp, 75, 95, 28, "Oil temp", "నూనె ఉష్ణోగ్రత", "°C");
    evalHigh(d.windingTemp, 90, 110, 20, "Winding temp", "వైండింగ్ వేడి", "°C");
    evalHigh(d.gasPpm, 300, 600, 24, "Gas/smoke", "వాయువు/పొగ", " ppm");
    evalHigh(d.loadCurrent, 80, 100, 12, "Load current", "లోడ్ కరెంట్", "A");
    evalHigh(d.vibrationG, 2.5, 4.5, 8, "Vibration", "కంపనం", "g");
    if (d.oilLevelPct != null) {
      if (d.oilLevelPct <= 20) {
        score += 8;
        factors.push(`${t("oilLevel")}: ${d.oilLevelPct}% (LOW)`);
      } else if (d.oilLevelPct <= 40) {
        score += 5;
        factors.push(`${t("oilLevel")}: ${d.oilLevelPct}%`);
      }
    }
    let ror = null;
    if (d.oilTemp != null && prev?.oilTemp != null && !d.isTest) {
      const dtMin = Math.max(0.05, (d.ts - prev.ts) / 60000);
      if (dtMin <= 15) {
        ror = (d.oilTemp - prev.oilTemp) / dtMin;
        if (ror >= 3) score += 12;
      }
    }
    const lowMsg = (d.msg || "").toLowerCase();
    if (lowMsg.includes("blast") || lowMsg.includes("fire") || lowMsg.includes("explosion")) {
      score = Math.max(score, 92);
    }
    const finalScore = Math.max(0, Math.min(100, Math.round(score)));
    const level =
      finalScore >= 75 ? "critical" :
      finalScore >= 52 ? "warning" :
      finalScore >= 32 ? "elevated" : "normal";
    return { score: finalScore, level, factors, ror };
  }

  function buildSmsText(d, a) {
    const prefix = d.isTest ? "[TEST] " : "";
    const gpsLine =
      d.lat != null && d.lng != null
        ? `GPS: ${d.lat.toFixed(6)}, ${d.lng.toFixed(6)}\nhttps://maps.google.com/?q=${d.lat.toFixed(6)},${d.lng.toFixed(6)}`
        : "GPS: N/A";
    if (state.lang === "te") {
      return `${prefix}TransGuard హెచ్చరిక [${t(a.level)}]\nట్రాన్స్‌ఫార్మర్: ${d.nodeId} | పేలుడు ప్రమాదం: ${a.score}%\nనూనె: ${d.oilTemp ?? "—"}°C | వాయువు: ${d.gasPpm ?? "—"}ppm | లోడ్: ${d.loadCurrent ?? "—"}A\n${d.msg ? d.msg + "\n" : ""}${gpsLine}`;
    }
    return `${prefix}TransGuard ALERT [${t(a.level)}]\nNode: ${d.nodeId} | Blast Risk: ${a.score}%\nOil: ${d.oilTemp ?? "—"}°C | Gas: ${d.gasPpm ?? "—"}ppm | Load: ${d.loadCurrent ?? "—"}A\n${d.msg ? d.msg + "\n" : ""}${gpsLine}`;
  }

  function handleIncoming(raw, isTest = false) {
    const parsed = parsePayload(raw, isTest);
    if (!parsed) {
      showToast("Invalid JSON / key=value payload");
      return;
    }
    const prev = state.history[state.history.length - 1];
    const assessment = assessRisk(parsed, prev);
    state.latest = parsed;
    state.assessment = assessment;
    if (!isTest) state.packetsRx += 1;
    state.history.push(parsed);
    if (state.history.length > 20) state.history.shift();

    if (assessment.level === "warning" || assessment.level === "critical" || parsed.msg || isTest) {
      state.alerts.unshift({
        id: Date.now() + Math.random(),
        ts: parsed.ts,
        nodeId: parsed.nodeId,
        level: assessment.level,
        score: assessment.score,
        sms: buildSmsText(parsed, assessment),
        lat: parsed.lat,
        lng: parsed.lng,
        isTest: parsed.isTest,
      });
      state.alerts = state.alerts.slice(0, 120);
      persist();
    }
    renderDashboard();
    renderAlerts();
  }

  function renderDashboard() {
    $("kpiContacts").textContent = state.contacts.filter((c) => c.enabled !== false).length;
    $("kpiAlerts").textContent = state.alerts.length;
    $("kpiPackets").textContent = state.packetsRx;
    const critCount = state.alerts.filter((a) => a.level === "critical").length;
    const badge = $("navAlertBadge");
    badge.textContent = critCount;
    badge.classList.toggle("hidden", critCount === 0);

    const pill = $("linkPill");
    pill.className = `status-pill ${state.linkStatus}`;
    $("linkPillText").textContent = t(state.linkStatus);
    const timeStr = state.latest ? new Date(state.latest.ts).toLocaleTimeString() : "—";
    $("linkMeta").textContent = `${state.config.endpoint} • ${timeStr}`;

    // Gauge
    const a = state.assessment;
    const d = state.latest;
    const rPill = $("riskPill");
    const lvl = a?.level || "standby";
    rPill.className = `status-pill ${lvl}`;
    $("riskPillText").textContent = t(lvl);
    $("gaugeStatus").textContent = t(lvl);
    $("gaugeScore").textContent = a ? `${a.score}%` : "—";
    $("gaugeScore").style.color = a ? `var(--${lvl})` : "var(--muted)";
    $("gaugeArc").style.strokeDashoffset = 326.7 * (1 - (a ? a.score : 0) / 100);
    $("rorLabel").textContent = a?.ror != null ? `Thermal Δ: ${a.ror >= 0 ? "+" : ""}${a.ror.toFixed(1)}°C/m` : "Thermal Δ: —";

    const fBox = $("factorsBox");
    if (a?.factors?.length) {
      fBox.classList.remove("hidden");
      fBox.innerHTML = a.factors.map((f) => `<div>• ${escapeHtml(f)}</div>`).join("");
    } else {
      fBox.classList.add("hidden");
    }

    $("broadcastSmsBtn").disabled = !d;
    $("copyAlertBtn").disabled = !d;

    // GPS
    const hasGps = d && d.lat != null && d.lng != null && !(d.lat === 0 && d.lng === 0);
    $("gpsNodeLabel").textContent = d?.nodeId || state.config.nodeId;
    if (hasGps) {
      $("gpsLat").textContent = `LAT  ${d.lat.toFixed(6)}°`;
      $("gpsLng").textContent = `LNG  ${d.lng.toFixed(6)}°`;
      $("gpsHint").classList.add("hidden");
      $("radarPin").classList.remove("hidden");
      $("openMapsBtn").classList.remove("disabled");
      $("openMapsBtn").href = `https://maps.google.com/?q=${d.lat},${d.lng}`;
      $("copyGpsBtn").disabled = false;
      if (d.sats != null) {
        $("satBadge").classList.remove("hidden");
        $("satBadge").textContent = `Sats: ${Math.round(d.sats)}`;
      }
    } else {
      $("gpsLat").textContent = "LAT —";
      $("gpsLng").textContent = "LNG —";
      $("gpsHint").classList.remove("hidden");
      $("radarPin").classList.add("hidden");
      $("openMapsBtn").classList.add("disabled");
      $("copyGpsBtn").disabled = true;
      $("satBadge").classList.add("hidden");
    }

    // Message banner
    if (d?.msg) {
      $("espMsgBanner").classList.remove("hidden");
      $("espMsgText").textContent = d.msg;
    } else {
      $("espMsgBanner").classList.add("hidden");
    }

    // Sensor grid
    const metrics = [
      { key: "oilTemp", val: d?.oilTemp, unit: "°C", max: 120, warn: 75, crit: 95, low: false },
      { key: "windingTemp", val: d?.windingTemp, unit: "°C", max: 140, warn: 90, crit: 110, low: false },
      { key: "gasLevel", val: d?.gasPpm, unit: "ppm", max: 900, warn: 300, crit: 600, low: false },
      { key: "loadCurrent", val: d?.loadCurrent, unit: "A", max: 130, warn: 80, crit: 100, low: false },
      { key: "oilLevel", val: d?.oilLevelPct, unit: "%", max: 100, warn: 40, crit: 20, low: true },
      { key: "vibration", val: d?.vibrationG, unit: "g", max: 6, warn: 2.5, crit: 4.5, low: false },
      { key: "humidity", val: d?.humidityPct, unit: "%", max: 100, warn: 99, crit: 99, low: false },
      { key: "lineVoltage", val: d?.voltageV, unit: "V", max: 280, warn: 255, crit: 270, low: false },
    ];
    $("sensorGrid").innerHTML = metrics
      .map((m) => {
        const has = m.val != null;
        let color = "var(--muted)";
        if (has) {
          if (m.low) color = m.val <= m.crit ? "var(--critical)" : m.val <= m.warn ? "var(--warning)" : "var(--normal)";
          else color = m.val >= m.crit ? "var(--critical)" : m.val >= m.warn ? "var(--warning)" : "var(--normal)";
        }
        const pct = has ? Math.min(100, Math.max(0, (m.val / m.max) * 100)) : 0;
        const txt = has ? (m.unit === "ppm" || m.unit === "%" ? Math.round(m.val) : m.val.toFixed(1)) : "—";
        return `
          <div class="card sensor-card">
            <div class="sensor-top"><span class="sensor-name">${escapeHtml(t(m.key))}</span></div>
            <div class="sensor-val-row">
              <div><span class="sensor-val">${txt}</span><span class="sensor-unit" style="color:${color}">${has ? m.unit : ""}</span></div>
            </div>
            <div class="bar-track"><div class="bar-fill" style="width:${pct}%;background:${color}"></div></div>
          </div>`;
      })
      .join("");
  }

  function renderAlerts() {
    const list = $("alertsList");
    const items = state.alerts.filter((a) =>
      state.alertFilter === "ALL" ? true : a.level.toUpperCase() === state.alertFilter,
    );
    if (!items.length) {
      list.innerHTML = `<div class="card empty-state">${escapeHtml(t("noAlerts"))}</div>`;
      return;
    }
    list.innerHTML = items
      .map(
        (a) => `
      <div class="card">
        <div class="card-head">
          <span class="status-pill ${a.level}"><span class="dot"></span>${escapeHtml(t(a.level))} • ${a.score}%</span>
          <span class="mono-label">${new Date(a.ts).toLocaleString()}</span>
        </div>
        <pre class="code-box">${escapeHtml(a.sms)}</pre>
        <div class="btn-row" style="margin-top:10px">
          <button class="btn btn-primary btn-sm" data-send-sms="${a.id}">${escapeHtml(t("broadcastSms"))}</button>
          ${a.lat != null && a.lng != null ? `<a class="btn btn-outline btn-sm" target="_blank" rel="noopener" href="https://maps.google.com/?q=${a.lat},${a.lng}">${escapeHtml(t("openMaps"))}</a>` : ""}
        </div>
      </div>`,
      )
      .join("");
  }

  function renderContacts() {
    const list = $("contactsList");
    if (!state.contacts.length) {
      list.innerHTML = `<div class="card empty-state">${escapeHtml(t("noContacts"))}</div>`;
      return;
    }
    list.innerHTML = state.contacts
      .map(
        (c) => `
      <div class="card">
        <div class="card-head">
          <div>
            <strong>${escapeHtml(c.name)}</strong>
            <div class="mono-label">${escapeHtml(c.phone)}</div>
            <div class="sub-label">${escapeHtml(c.role || "Engineer")} • ${escapeHtml(c.filter)}</div>
          </div>
          <div class="btn-row">
            <button class="btn btn-outline btn-sm" data-edit-contact="${c.id}">Edit</button>
            <button class="btn btn-danger btn-sm" data-del-contact="${c.id}">Del</button>
          </div>
        </div>
      </div>`,
      )
      .join("");
  }

  function openSmsUri(text) {
    const phones = state.contacts.filter((c) => c.enabled !== false).map((c) => c.phone.replace(/[^0-9+]/g, "")).join(",");
    if (!phones) {
      navigator.clipboard?.writeText(text);
      showToast(t("noContacts"));
      return;
    }
    window.location.href = `sms:${phones}?body=${encodeURIComponent(text)}`;
  }

  async function pingOnce() {
    state.linkStatus = "connecting";
    renderDashboard();
    try {
      const res = await fetch(state.config.endpoint, { cache: "no-store" });
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      const text = await res.text();
      state.linkStatus = "live";
      handleIncoming(text, false);
    } catch (err) {
      state.linkStatus = "error";
      renderDashboard();
      showToast(`ESP32 Error: ${err.message}`);
    }
  }

  function stopMonitoring() {
    clearInterval(state.pollTimer);
    state.pollTimer = null;
    if (state.ws) {
      state.ws.close();
      state.ws = null;
    }
    state.monitoring = false;
    state.linkStatus = "offline";
    applyTranslations();
  }

  function startMonitoring() {
    stopMonitoring();
    state.monitoring = true;
    state.linkStatus = "connecting";
    applyTranslations();

    if (state.config.protocol === "ws") {
      try {
        const ws = new WebSocket(state.config.endpoint);
        state.ws = ws;
        ws.onopen = () => {
          state.linkStatus = "live";
          renderDashboard();
        };
        ws.onmessage = (e) => handleIncoming(e.data, false);
        ws.onerror = () => {
          state.linkStatus = "error";
          renderDashboard();
        };
        ws.onclose = () => {
          if (state.monitoring) {
            state.linkStatus = "offline";
            renderDashboard();
          }
        };
      } catch (err) {
        state.linkStatus = "error";
        showToast(err.message);
      }
    } else {
      pingOnce();
      state.pollTimer = setInterval(pingOnce, Math.max(1, state.config.pollIntervalSec) * 1000);
    }
  }

  function switchTab(tab) {
    document.querySelectorAll(".tab-panel").forEach((p) => p.classList.remove("active"));
    $(`tab-${tab}`).classList.add("active");
    document.querySelectorAll("[data-tab]").forEach((b) => b.classList.toggle("active", b.dataset.tab === tab));
    const titleKey = { dashboard: "navMonitor", alerts: "navAlerts", contacts: "navContacts", esp32: "navEsp32" }[tab];
    $("pageTitle").textContent = t(titleKey);
  }

  function escapeHtml(str) {
    return String(str).replace(/[&<>"']/g, (m) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[m]));
  }

  // Event wiring
  $("sampleJsonBox").textContent = SAMPLE_JSON;
  $("cfgProtocol").value = state.config.protocol;
  $("cfgNodeId").value = state.config.nodeId;
  $("cfgEndpoint").value = state.config.endpoint;
  $("cfgInterval").value = state.config.pollIntervalSec;
  $("cfgIntervalVal").textContent = `${state.config.pollIntervalSec}s`;

  $("splash").addEventListener("click", () => $("splash").classList.add("fade-out"));
  setTimeout(() => $("splash").classList.add("fade-out"), 2400);

  if (!state.safetyAccepted) $("safetyModal").classList.remove("hidden");
  $("acceptSafetyBtn").addEventListener("click", () => {
    state.safetyAccepted = true;
    persist();
    $("safetyModal").classList.add("hidden");
  });
  $("openPrivacySidebar").addEventListener("click", () => $("safetyModal").classList.remove("hidden"));

  document.querySelectorAll("[data-tab]").forEach((b) => b.addEventListener("click", () => switchTab(b.dataset.tab)));
  document.querySelectorAll("[data-jump]").forEach((b) => b.addEventListener("click", () => switchTab(b.dataset.jump)));

  $("langToggle").addEventListener("click", () => {
    state.lang = state.lang === "en" ? "te" : "en";
    persist();
    applyTranslations();
  });
  document.querySelectorAll(".lang-card").forEach((b) =>
    b.addEventListener("click", () => {
      state.lang = b.dataset.lang;
      persist();
      applyTranslations();
    }),
  );

  const toggleTheme = () => {
    state.theme = state.theme === "dark" ? "light" : "dark";
    persist();
    applyTranslations();
  };
  $("themeToggleTop").addEventListener("click", toggleTheme);
  $("themeToggleSidebar").addEventListener("click", toggleTheme);

  $("pingBtn").addEventListener("click", pingOnce);
  $("toggleMonitorBtn").addEventListener("click", () => (state.monitoring ? stopMonitoring() : startMonitoring()));
  $("cfgStartBtn").addEventListener("click", () => (state.monitoring ? stopMonitoring() : startMonitoring()));

  $("cfgInterval").addEventListener("input", (e) => ($("cfgIntervalVal").textContent = `${e.target.value}s`));
  $("espConfigForm").addEventListener("submit", (e) => {
    e.preventDefault();
    state.config = {
      protocol: $("cfgProtocol").value,
      nodeId: $("cfgNodeId").value.trim() || "TX-01",
      endpoint: $("cfgEndpoint").value.trim(),
      pollIntervalSec: parseInt($("cfgInterval").value, 10) || 3,
    };
    persist();
    applyTranslations();
    showToast(t("saved"));
  });

  $("copyJsonBtn").addEventListener("click", () => {
    navigator.clipboard?.writeText(SAMPLE_JSON);
    showToast(t("copied"));
  });
  $("copyGpsBtn").addEventListener("click", () => {
    if (state.latest?.lat != null) {
      navigator.clipboard?.writeText(`${state.latest.lat.toFixed(6)}, ${state.latest.lng.toFixed(6)}`);
      showToast(t("copied"));
    }
  });
  $("copyAlertBtn").addEventListener("click", () => {
    if (state.latest && state.assessment) {
      navigator.clipboard?.writeText(buildSmsText(state.latest, state.assessment));
      showToast(t("copied"));
    }
  });
  $("broadcastSmsBtn").addEventListener("click", () => {
    if (state.latest && state.assessment) openSmsUri(buildSmsText(state.latest, state.assessment));
  });

  // Alerts filters & actions
  document.querySelectorAll("[data-alert-filter]").forEach((btn) =>
    btn.addEventListener("click", () => {
      state.alertFilter = btn.dataset.alertFilter;
      document.querySelectorAll("[data-alert-filter]").forEach((x) => x.classList.toggle("active", x === btn));
      renderAlerts();
    }),
  );
  $("clearAlertsBtn").addEventListener("click", () => {
    state.alerts = [];
    persist();
    renderAlerts();
    renderDashboard();
  });
  $("alertsList").addEventListener("click", (e) => {
    const id = e.target.closest("[data-send-sms]")?.dataset.sendSms;
    if (id) {
      const found = state.alerts.find((a) => String(a.id) === String(id));
      if (found) openSmsUri(found.sms);
    }
  });

  // Contacts CRUD
  $("addContactBtn").addEventListener("click", () => {
    $("contactId").value = "";
    $("contactForm").reset();
    $("contactModal").classList.remove("hidden");
  });
  $("cancelContactBtn").addEventListener("click", () => $("contactModal").classList.add("hidden"));
  $("contactForm").addEventListener("submit", (e) => {
    e.preventDefault();
    const id = $("contactId").value;
    const rec = {
      id: id ? Number(id) : Date.now(),
      name: $("contactName").value.trim(),
      phone: $("contactPhone").value.trim(),
      role: $("contactRole").value.trim() || "Engineer",
      filter: $("contactFilter").value,
      enabled: true,
    };
    if (id) state.contacts = state.contacts.map((c) => (c.id === rec.id ? rec : c));
    else state.contacts.push(rec);
    persist();
    $("contactModal").classList.add("hidden");
    renderContacts();
    renderDashboard();
  });
  $("contactsList").addEventListener("click", (e) => {
    const editId = e.target.closest("[data-edit-contact]")?.dataset.editContact;
    const delId = e.target.closest("[data-del-contact]")?.dataset.delContact;
    if (editId) {
      const c = state.contacts.find((x) => String(x.id) === String(editId));
      if (c) {
        $("contactId").value = c.id;
        $("contactName").value = c.name;
        $("contactPhone").value = c.phone;
        $("contactRole").value = c.role;
        $("contactFilter").value = c.filter;
        $("contactModal").classList.remove("hidden");
      }
    }
    if (delId) {
      state.contacts = state.contacts.filter((x) => String(x.id) !== String(delId));
      persist();
      renderContacts();
      renderDashboard();
    }
  });

  // Collapsible tester
  $("toggleTesterBtn").addEventListener("click", () => {
    const open = !$("testerBody").classList.toggle("hidden");
    $("testerChevron").textContent = open ? "▲" : "▼";
  });
  document.querySelectorAll("[data-test]").forEach((btn) =>
    btn.addEventListener("click", () => {
      const lvl = btn.dataset.test;
      const presets = {
        NORMAL: { id: state.config.nodeId, oil_temp: 54.2, winding_temp: 66.8, gas: 112, current: 46.5, oil_level: 86, vibration: 0.6, humidity: 48, voltage: 230.2, lat: 17.385044, lng: 78.486671, sats: 11, msg: "Transformer operating normally", test: true },
        WARNING: { id: state.config.nodeId, oil_temp: 82.4, winding_temp: 96.1, gas: 385, current: 88.2, oil_level: 34, vibration: 2.9, humidity: 61, voltage: 241.0, lat: 17.385044, lng: 78.486671, sats: 9, msg: "Oil temp and gas approaching warning threshold", test: true },
        CRITICAL: { id: state.config.nodeId, oil_temp: 103.8, winding_temp: 118.5, gas: 742, current: 114.6, oil_level: 18, vibration: 5.1, humidity: 74, voltage: 251.4, lat: 17.385044, lng: 78.486671, sats: 10, msg: "CRITICAL OVERHEAT & FLAMMABLE GAS SPIKE - BLAST RISK IMMINENT", test: true },
      };
      handleIncoming(JSON.stringify(presets[lvl]), true);
      switchTab("dashboard");
    }),
  );
  $("injectCustomBtn").addEventListener("click", () => {
    const raw = $("customPayload").value.trim();
    if (raw) {
      handleIncoming(raw, true);
      switchTab("dashboard");
    }
  });

  applyTranslations();
})();
