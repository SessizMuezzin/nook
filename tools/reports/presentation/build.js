// Nook – final presentation (v1.0.0). Numbers come from data.json (repo, CI runs, flow metrics).
// Run: npm install pptxgenjs react react-dom react-icons sharp; PPTX_SKILL=<dir with scripts/apply_theme.js> node build.js
const pptxgen = require("pptxgenjs");
const React = require("react");
const ReactDOMServer = require("react-dom/server");
const sharp = require("sharp");
const fa = require("react-icons/fa");
const path = require("path");
const fs = require("fs");
const { applyTheme } = require(process.env.PPTX_SKILL + "/scripts/apply_theme.js");

const D = JSON.parse(fs.readFileSync(path.join(__dirname, "data.json"), "utf8"));
const SHOTS = path.resolve(__dirname, D.shots);
const OUT = path.resolve(__dirname, D.out);

const THEME = {
  name: "Nook",
  headFontFace: "Cambria",
  bodyFontFace: "Calibri",
  colors: {
    dk1: "1B2A2F", lt1: "FFFFFF", dk2: "16423C", lt2: "EEF4F2",
    accent1: "16423C", accent2: "E3A33B", accent3: "5C8D89", accent4: "C2DCD6",
    accent5: "B4523A", accent6: "7A8A8F", hlink: "16423C", folHlink: "5C8D89",
  },
};
const HEX = THEME.colors;

async function icon(Comp, color, size = 256) {
  const svg = ReactDOMServer.renderToStaticMarkup(React.createElement(Comp, { color: "#" + color, size: String(size) }));
  const buf = await sharp(Buffer.from(svg)).png().toBuffer();
  return "image/png;base64," + buf.toString("base64");
}

(async () => {
  const pres = new pptxgen();
  pres.layout = "LAYOUT_WIDE"; // 13.33 x 7.5
  pres.theme = { headFontFace: THEME.headFontFace, bodyFontFace: THEME.bodyFontFace };
  pres.title = "Nook – final presentation";
  pres.author = "Nook team";
  const C = pres.SchemeColor;

  pres.defineSlideMaster({
    title: "DARK",
    background: { color: C.text2 },
    objects: [
      { placeholder: { options: { name: "title", type: "title", x: 0.8, y: 2.3, w: 11.7, h: 1.4, fontSize: 54, bold: true, color: C.background1, fontFace: THEME.headFontFace, valign: "bottom", align: "left" }, text: "" } },
      { placeholder: { options: { name: "body", type: "body", x: 0.8, y: 3.85, w: 11.7, h: 1.0, fontSize: 22, color: C.accent4, valign: "top" }, text: "" } },
    ],
  });
  pres.defineSlideMaster({
    title: "CONTENT",
    background: { color: C.background1 },
    margin: [0.5, 0.6, 0.6, 0.6],
    objects: [
      { placeholder: { options: { name: "title", type: "title", x: 0.6, y: 0.4, w: 12.1, h: 0.9, fontSize: 34, bold: true, color: C.text2, fontFace: THEME.headFontFace, valign: "middle" }, text: "" } },
    ],
    slideNumber: { x: 12.4, y: 7.0, w: 0.6, h: 0.3, fontSize: 10, color: "7A8A8F" },
  });

  const I = {
    book: await icon(fa.FaCalendarCheck, HEX.dk2), desk: await icon(fa.FaClipboardList, HEX.dk2),
    lab: await icon(fa.FaFlask, HEX.dk2), block: await icon(fa.FaTools, HEX.dk2),
    check: await icon(fa.FaCheckCircle, HEX.accent3), warn: await icon(fa.FaExclamationTriangle, HEX.accent5),
    user: await icon(fa.FaUserCircle, HEX.dk2), arrow: await icon(fa.FaArrowRight, HEX.accent3),
    git: await icon(fa.FaCodeBranch, "FFFFFF"), box: await icon(fa.FaDocker, "FFFFFF"),
    server: await icon(fa.FaServer, "FFFFFF"), vial: await icon(fa.FaVial, "FFFFFF"), undo: await icon(fa.FaUndoAlt, "FFFFFF"),
  };

  const card = (s, x, y, w, h, name) => s.addShape(pres.shapes.ROUNDED_RECTANGLE, {
    x, y, w, h, rectRadius: 0.12, fill: { color: C.background2 }, line: { color: C.background2 }, objectName: name,
  });
  const iconDot = (s, img, x, y, d, name) => {
    s.addShape(pres.shapes.OVAL, { x, y, w: d, h: d, fill: { color: C.accent4 }, line: { color: C.accent4 }, objectName: name + " circle" });
    s.addImage({ data: img, x: x + d * 0.22, y: y + d * 0.22, w: d * 0.56, h: d * 0.56, objectName: name + " icon", altText: name });
  };
  const who = (s, name, dark) => s.addText("Speaker: " + name, { isTextBox: true, margin: 0, x: 0.6, y: 7.0, w: 4, h: 0.3, fontSize: 10, color: dark ? C.accent4 : "7A8A8F", objectName: "speaker" });
  const txt = (s, text, o) => s.addText(text, Object.assign({ isTextBox: true, margin: 0, fontSize: 15, color: C.text1, valign: "top" }, o));

  // 1 Title -----------------------------------------------------------------
  pres.addSection({ title: "Muhammet (0:00–1:15)" });
  let s = pres.addSlide({ masterName: "DARK", sectionTitle: "Muhammet (0:00–1:15)" });
  s.addText("Nook", { placeholder: "title" });
  who(s, "Muhammet", true);
  s.addText("Study room and computer-lab reservation · final release v1.0.0", { placeholder: "body" });
  txt(s, "Muhammet Gülden · Sinem Işık · Sema Çakıcı · Umut Türk", { x: 0.8, y: 5.6, w: 11.7, h: 0.4, fontSize: 16, color: C.background1, objectName: "team" });
  txt(s, "Software Engineering – Semester Project 2026 Fall · Topic 1 · Kanban", { x: 0.8, y: 6.05, w: 11.7, h: 0.4, fontSize: 13, color: C.accent4, objectName: "course" });
  s.addNotes("[Muhammet, ~20 s] Good morning. We are team Nook: Sinem, Sema, Umut and I, Muhammet. Nook is a reservation system for the library's study rooms and computer labs. We built it in six weeks with Kanban and test-first development.\n\nTürkçe: Günaydın. Biz Nook ekibiyiz: Sinem, Sema, Umut ve ben Muhammet. Nook, kütüphanenin çalışma odaları ve bilgisayar laboratuvarları için bir rezervasyon sistemi. Altı haftada Kanban ve test önce geliştirmeyle yaptık.");

  // 2 Problem ---------------------------------------------------------------
  s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Muhammet (0:00–1:15)" });
  s.addText("A paper list could not keep up with the desk", { placeholder: "title" });
  who(s, "Muhammet", false);
  const stats = [["6 + 2", "study rooms + computer labs"], ["08–22", "opening hours, every day"], ["30 min–3 h", "booking length, 14 days ahead"]];
  stats.forEach(([n, l], i) => {
    const x = 0.6 + i * 4.1;
    card(s, x, 1.6, 3.8, 2.0, "stat " + i);
    txt(s, n, { x: x + 0.3, y: 1.8, w: 3.2, h: 0.9, fontSize: 40, bold: true, color: C.text2, fontFace: THEME.headFontFace, objectName: "stat value " + i });
    txt(s, l, { x: x + 0.3, y: 2.75, w: 3.2, h: 0.6, fontSize: 15, color: C.text1, objectName: "stat label " + i });
  });
  txt(s, [
    { text: "What the client told us (written session, 17 Dec 2026)", options: { bold: true, breakLine: true, fontSize: 17, color: C.text2 } },
    { text: "Two groups were written into the same slot; entries were erased or unreadable.", options: { bullet: true, breakLine: true } },
    { text: "Queues at the desk at peak hours; nobody knew who did not show up.", options: { bullet: true, breakLine: true } },
    { text: "Labs are scarce, so the desk must approve them.", options: { bullet: true } },
  ], { x: 0.6, y: 4.1, w: 12.1, h: 2.4, paraSpaceAfter: 6, objectName: "client pains" });
  s.addNotes("[Muhammet, ~30 s] Today the desk uses a paper list. Our client told us what goes wrong: two groups are written into the same slot, entries get erased, there are queues at peak hours, and labs need approval because they are scarce. The library has six study rooms and two labs, open from eight to ten, with bookings of thirty minutes to three hours, up to fourteen days ahead.\n\nTürkçe: Bugün masa kâğıt liste kullanıyor. Müşterimiz neyin ters gittiğini anlattı: aynı saate iki grup yazılıyor, kayıtlar siliniyor, yoğun saatlerde kuyruk oluyor ve laboratuvarlar az olduğu için onay gerekiyor. Kütüphanede altı çalışma odası ve iki lab var; sekizden ona kadar açık, rezervasyon otuz dakika ile üç saat arası, en çok on dört gün sonrası.");

  // 3 What Nook does --------------------------------------------------------
  s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Muhammet (0:00–1:15)" });
  s.addText("Book in seconds, run the desk from one screen", { placeholder: "title" });
  who(s, "Muhammet", false);
  const feats = [
    [I.book, "Book and cancel", "free-room grid, clash-free booking, cancel until the start, end early"],
    [I.desk, "Desk day view", "who is in which room, reasons for staff actions"],
    [I.lab, "Lab approval", "requests wait; a rejection needs a reason the student sees"],
    [I.block, "Maintenance blocks", "close a room for cleaning or events, up to 14 days ahead"],
  ];
  feats.forEach(([img, h, b], i) => {
    const y = 1.55 + i * 1.3;
    iconDot(s, img, 0.6, y, 0.85, h);
    txt(s, h, { x: 1.65, y: y - 0.02, w: 4.3, h: 0.4, fontSize: 18, bold: true, color: C.text2, objectName: "feature " + i });
    txt(s, b, { x: 1.65, y: y + 0.4, w: 4.3, h: 0.75, fontSize: 14, objectName: "feature text " + i });
  });
  s.addImage({ path: path.join(SHOTS, "ui-2-student.png"), x: 6.3, y: 1.5, w: 6.4, h: 5.0, sizing: { type: "contain", w: 6.4, h: 5.0 }, objectName: "student screen", altText: "Student view with the availability grid" });
  s.addNotes("[Muhammet, ~25 s] Nook has four parts. Students see a grid of free rooms and book in a few clicks. The desk sees the whole day on one screen. Lab requests wait for approval, and a rejection needs a reason. And the desk can close a room for maintenance. Now Umut will talk about the requirements.\n\nTürkçe: Nook'un dört parçası var. Öğrenciler boş odaları tabloda görüp birkaç tıkla ayırtıyor. Masa günün tamamını tek ekranda görüyor. Lab istekleri onay bekliyor ve ret için gerekçe şart. Masa ayrıca odayı bakım için kapatabiliyor. Şimdi Umut gereksinimleri anlatacak.");

  // 4 Requirements ----------------------------------------------------------
  pres.addSection({ title: "Umut (1:15–2:30)" });
  s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Umut (1:15–2:30)" });
  s.addText("Ten requirement changes, each one traced", { placeholder: "title" });
  who(s, "Umut", false);
  [["11", "user requirements"], ["29", "system requirements"], ["6", "measurable NFRs"]].forEach(([n, l], i) => {
    const y = 1.55 + i * 1.6;
    card(s, 0.6, y, 3.3, 1.35, "req stat " + i);
    txt(s, n, { x: 0.85, y: y + 0.12, w: 2.9, h: 0.7, fontSize: 36, bold: true, color: C.text2, fontFace: THEME.headFontFace, objectName: "req value " + i });
    txt(s, l, { x: 0.85, y: y + 0.82, w: 2.9, h: 0.4, fontSize: 14, objectName: "req label " + i });
  });
  const crRows = [
    ["CR-01 / 02", "daily quota · lab approval", "instructor"],
    ["CR-03 / 04", "team rules · fixes after reviews", "team, reviews"],
    ["CR-05, 07, 08, 09", "members' own rules (K-5…K-8)", "members"],
    ["CR-10", "reason when staff end a booking early", "client"],
  ];
  const hdr = (t) => ({ text: t, options: { bold: true, color: C.background1, fill: { color: C.text2 } } });
  s.addTable([[hdr("Change"), hdr("What changed"), hdr("Asked by")], ...crRows.map((r) => r.map((c) => ({ text: c })))], {
    x: 4.3, y: 1.55, w: 8.4, colW: [2.2, 4.3, 1.9], fontSize: 14, color: C.text1, border: { type: "solid", pt: 0.75, color: "C2DCD6" },
    rowH: 0.55, valign: "middle", objectName: "change requests",
  });
  txt(s, "Every SR links to a UR or a CR, to its tests and its commits (traceability.md). Independent review 2 by a classmate led to SRS 1.7.",
    { x: 4.3, y: 4.6, w: 8.4, h: 1.0, fontSize: 15, objectName: "trace note" });
  s.addNotes("[Umut, ~30 s] We wrote eleven user requirements, twenty-nine system requirements and six measurable non-functional requirements. The requirements changed ten times: from the instructor, from the client, after reviews and from our own team. Every change is logged and traced to its tests and its commits. Let me show you the product.\n\nTürkçe: On bir kullanıcı gereksinimi, yirmi dokuz sistem gereksinimi ve ölçülebilir altı işlevsel olmayan gereksinim yazdık. Gereksinimler on kez değişti: hocadan, müşteriden, incelemelerden ve ekibimizden. Her değişiklik kayıtlı ve testlerine, commit'lerine bağlı. Size ürünü göstereyim.");

  // Demo (Umut) -------------------------------------------------------------
  s = pres.addSlide({ masterName: "DARK", sectionTitle: "Umut (1:15–2:30)" });
  s.addText("Live demo", { placeholder: "title" });
  s.addText("Three steps, about 40 seconds", { placeholder: "body" });
  who(s, "Umut", true);
  txt(s, [
    { text: "1  Student ayse books A-1 tomorrow 14:00–16:00", options: { breakLine: true } },
    { text: "2  ayse requests LAB-1 – it waits for approval", options: { breakLine: true } },
    { text: "3  Desk rejects it with a reason – the student sees the reason" },
  ], { x: 0.8, y: 5.0, w: 11.7, h: 1.4, fontSize: 18, color: C.background1, paraSpaceAfter: 6, objectName: "demo steps" });
  s.addNotes("[Umut, ~40 s] Switch to the browser (Nook already running, signed in as ayse, password nook-demo). 1) Pick tomorrow, click 14:00 and 16:00 on A-1, press Book: 'Booked'. 2) Click two slots on LAB-1, Book: status 'pending approval'. 3) Sign in as desk, Pending list, Reject with the reason 'Lab reserved for a course'. Say: 'The student now sees why the lab was rejected.' If the demo fails, open backup slide B6 with the screenshots. Then: 'Sema will explain how we tested it.'\n\nTürkçe: Tarayıcıya geç (Nook çalışıyor, ayse ile girilmiş, şifre nook-demo). 1) Yarını seç, A-1'de 14:00 ve 16:00'ya tıkla, Book: 'Booked'. 2) LAB-1'de iki aralık seç, Book: durum 'pending approval' (onay bekliyor). 3) desk ile gir, bekleyenler listesinde Reject, gerekçe 'Lab reserved for a course'. Şunu söyle: 'Öğrenci artık labın neden reddedildiğini görüyor.' Demo çalışmazsa B6 yedek slaytını aç. Sonra: 'Sema nasıl test ettiğimizi anlatacak.'");
  // 5 TDD ------------------------------------------------------------------
  pres.addSection({ title: "Sema (2:30–3:45)" });
  s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Sema (2:30–3:45)" });
  s.addText("22 test-first cycles, each with its red run on record", { placeholder: "title" });
  who(s, "Sema", false);
  txt(s, "22", { x: 0.6, y: 1.5, w: 3.5, h: 1.4, fontSize: 72, bold: true, color: C.text2, fontFace: THEME.headFontFace, objectName: "cycles value" });
  txt(s, "RED → GREEN (→ REFACTOR) cycles; raw Maven output committed with the code", { x: 0.6, y: 2.95, w: 3.5, h: 1.0, fontSize: 14, objectName: "cycles label" });
  card(s, 4.5, 1.55, 8.2, 1.6, "red example");
  txt(s, [
    { text: "Example – K-7b (Sema, NOOK-37), red run:", options: { bold: true, breakLine: true, color: C.text2 } },
    { text: "Status expected:<422> but was:<200>", options: { fontFace: "Courier New", fontSize: 16, color: "B4523A", breakLine: true } },
    { text: "staff could end someone else's booking without a reason – the rule did not exist yet", options: { fontSize: 13 } },
  ], { x: 4.8, y: 1.7, w: 7.7, h: 1.35, objectName: "red example text" });
  const own = [["Muhammet", "K-5 block horizon", "cycle 17"], ["Sinem", "K-6 pending limit", "cycle 18"], ["Umut", "K-8 started block", "cycle 19"], ["Sema", "K-7b end-now reason", "cycle 22"]];
  own.forEach(([n, k, c], i) => {
    const x = 4.5 + i * 2.1;
    card(s, x, 3.5, 1.95, 1.75, "own cycle " + i);
    txt(s, n, { x: x + 0.15, y: 3.62, w: 1.7, h: 0.4, fontSize: 16, bold: true, color: C.text2, objectName: "own name " + i });
    txt(s, k, { x: x + 0.15, y: 4.05, w: 1.7, h: 0.75, fontSize: 13, objectName: "own kit " + i });
    txt(s, c, { x: x + 0.15, y: 4.8, w: 1.7, h: 0.35, fontSize: 12, color: "5C8D89", objectName: "own cycle no " + i });
  });
  txt(s, "Every member owns one cycle. Most code was written with AI help – this is stated per cycle in ai-usage.md.",
    { x: 0.6, y: 5.7, w: 12.1, h: 0.6, fontSize: 14, color: "5C8D89", italic: true, objectName: "tdd note" });
  s.addNotes("[Sema, ~30 s] Every rule started with a failing test. We have twenty-two test-first cycles, and the red run of each one is stored in the repository, so you can check it. Every member owns one cycle. In mine, the test first failed with 'expected 422 but was 200': staff could end someone's booking without a reason. Then I wrote the code that made it pass.\n\nTürkçe: Her kural başarısız bir testle başladı. Yirmi iki test önce döngümüz var ve her birinin kırmızı koşusu depoda kayıtlı, kontrol edilebilir. Her üyenin bir döngüsü var. Benimkinde test önce '422 bekleniyordu ama 200 geldi' diye düştü: görevli başkasının rezervasyonunu gerekçesiz bitirebiliyordu. Sonra testi geçiren kodu yazdım.");

  // 6 Tests chart ------------------------------------------------------------
  s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Sema (2:30–3:45)" });
  s.addText("183 automated tests guard the rules", { placeholder: "title" });
  who(s, "Sema", false);
  s.addChart(pres.charts.BAR, [{ name: "Tests", labels: ["Unit", "Integration + acceptance"], values: [D.unit, D.it] }], {
    x: 0.6, y: 1.5, w: 6.4, h: 4.6, barDir: "bar", chartColors: [HEX.dk2], showValue: true, dataLabelPosition: "outEnd",
    dataLabelColor: HEX.dk1, dataLabelFontSize: 14, dataLabelFontFace: "+mn-lt",
    catAxisLabelColor: HEX.dk1, catAxisLabelFontSize: 14, catAxisLabelFontFace: "+mn-lt", valAxisHidden: true,
    valGridLine: { style: "none" }, catGridLine: { style: "none" }, showLegend: false,
    showTitle: true, title: "Tests in v1.0.0 (all green)", titleFontSize: 16, titleColor: HEX.dk2, titleFontFace: "+mn-lt", objectName: "test chart",
  });
  [["99 % / 98 %", "line coverage of domain / service (gate 80 %)"], ["5 / 5", "runs fail when the room lock is removed (fault injection)"], ["14", "defects logged with cause and fix"]].forEach(([n, l], i) => {
    const y = 1.6 + i * 1.55;
    txt(s, n, { x: 7.5, y, w: 5.2, h: 0.75, fontSize: 32, bold: true, color: C.text2, fontFace: THEME.headFontFace, objectName: "test stat " + i });
    txt(s, l, { x: 7.5, y: y + 0.72, w: 5.2, h: 0.6, fontSize: 14, objectName: "test stat label " + i });
  });
  s.addNotes("[Sema, ~20 s] In total, 183 automated tests guard the rules. Line coverage of the rule core is ninety-nine and ninety-eight percent. We also proved that the tests can fail: when we removed the room lock, the concurrency test failed five times out of five.\n\nTürkçe: Toplam 183 otomatik test kuralları koruyor. Kural çekirdeğinin satır kapsamı yüzde doksan dokuz ve doksan sekiz. Testlerin gerçekten düşebildiğini de kanıtladık: oda kilidini kaldırınca eşzamanlılık testi beşte beş düştü.");

  // 7 Pipeline -------------------------------------------------------------
  s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Sema (2:30–3:45)" });
  s.addText("Every push is built, tested, deployed and checked", { placeholder: "title" });
  who(s, "Sema", false);
  const steps = [[I.git, "Build + test", "mvnw verify, coverage gate"], [I.box, "Image", "GitHub Container Registry"], [I.server, "Deploy", D.deployShort], [I.vial, "Acceptance", "smoke + tests on the deployed system"], [I.undo, "Rollback drill", D.drillShort]];
  steps.forEach(([img, h, b], i) => {
    const x = 0.6 + i * 2.5;
    s.addShape(pres.shapes.OVAL, { x: x + 0.55, y: 1.7, w: 1.1, h: 1.1, fill: { color: C.accent1 }, line: { color: C.accent1 }, objectName: "step circle " + i });
    s.addImage({ data: img, x: x + 0.82, y: 1.97, w: 0.56, h: 0.56, objectName: "step icon " + i, altText: h });
    if (i < steps.length - 1) s.addImage({ data: I.arrow, x: x + 2.0, y: 2.08, w: 0.35, h: 0.35, objectName: "step arrow " + i, altText: "then" });
    txt(s, h, { x, y: 3.0, w: 2.2, h: 0.4, fontSize: 16, bold: true, color: C.text2, align: "center", objectName: "step title " + i });
    txt(s, b, { x, y: 3.42, w: 2.2, h: 0.9, fontSize: 13, align: "center", objectName: "step text " + i });
  });
  card(s, 0.6, 4.75, 12.1, 1.6, "pipeline facts");
  txt(s, [
    { text: "Real failures, real fixes: ", options: { bold: true, color: C.text2 } },
    { text: "DEF-13 – scripts were not executable, the first runs failed in 1 s. DEF-14 – the acceptance check showed green although no test ran; it now fails without test reports.", options: { breakLine: true } },
    { text: "Release v1.0.0: ", options: { bold: true, color: C.text2 } },
    { text: D.runShort },
  ], { x: 0.9, y: 4.9, w: 11.5, h: 1.35, fontSize: 14, paraSpaceAfter: 4, objectName: "pipeline facts text" });
  s.addNotes("[Sema, ~25 s] Every push goes through our pipeline: build and test, a Docker image, deployment to a test environment with PostgreSQL, and acceptance tests against the running system. Version 1.0.0 was healthy after twenty-nine seconds. In the rollback drill a broken release was rolled back automatically in seventy-five seconds, and no data was lost.\n\nTürkçe: Her push hattımızdan geçiyor: derleme ve test, Docker imajı, PostgreSQL'li test ortamına dağıtım ve çalışan sisteme karşı kabul testleri. 1.0.0 sürümü yirmi dokuz saniyede sağlıklıydı. Geri alma tatbikatında bozuk sürüm yetmiş beş saniyede otomatik geri alındı ve veri kaybolmadı.");

  // 8 Kanban ---------------------------------------------------------------
  pres.addSection({ title: "Sinem (3:45–5:00)" });
  s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Sinem (3:45–5:00)" });
  s.addText("Kanban showed us our bottleneck: the review queue", { placeholder: "title" });
  who(s, "Sinem", false);
  s.addChart(pres.charts.BAR, [{ name: "Review wait (h)", labels: ["Stacked PRs #9–#20 (avg)", "Member kits #26–#28 (avg)", "All 37 PRs (median)"], values: [39.0, 1.5, 1.9] }], {
    x: 0.6, y: 1.5, w: 7.0, h: 4.8, barDir: "col", chartColors: [HEX.dk2], showValue: true, dataLabelPosition: "outEnd",
    dataLabelColor: HEX.dk1, dataLabelFontSize: 14, dataLabelFontFace: "+mn-lt", dataLabelFormatCode: "0.0\" h\"",
    catAxisLabelColor: HEX.dk1, catAxisLabelFontSize: 13, catAxisLabelFontFace: "+mn-lt", valAxisHidden: true,
    valGridLine: { style: "none" }, catGridLine: { style: "none" }, showLegend: false,
    showTitle: true, title: "Review wait: PR opened → merged (hours)", titleFontSize: 16, titleColor: HEX.dk2, titleFontFace: "+mn-lt", objectName: "review chart",
  });
  txt(s, [
    { text: "WIP limits", options: { bold: true, color: C.text2, breakLine: true, fontSize: 17 } },
    { text: "In Progress 3, Review 2 (kanban-policies.md)", options: { breakLine: true } },
    { text: " ", options: { breakLine: true, fontSize: 8 } },
    { text: "What we changed", options: { bold: true, color: C.text2, breakLine: true, fontSize: 17 } },
    { text: "one item per PR, fixed reviewers, a review slot", options: { breakLine: true } },
    { text: " ", options: { breakLine: true, fontSize: 8 } },
    { text: "What we still got wrong", options: { bold: true, color: "B4523A", breakLine: true, fontSize: 17 } },
    { text: "four PRs were merged before their review" },
  ], { x: 8.1, y: 1.7, w: 4.6, h: 4.4, fontSize: 15, objectName: "kanban notes" });
  s.addNotes("[Sinem, ~25 s] We used Kanban with WIP limits. Our flow metrics showed the bottleneck: twelve stacked pull requests waited about forty hours for review. After we moved to one item per pull request, the median wait fell to under two hours. To be honest, four pull requests were still merged before their review.\n\nTürkçe: WIP sınırlarıyla Kanban kullandık. Akış ölçümlerimiz darboğazı gösterdi: birbirine bağlı on iki PR incelemede yaklaşık kırk saat bekledi. PR başına tek işe geçince ortanca bekleme iki saatin altına indi. Dürüst olmak gerekirse dört PR yine de incelenmeden birleştirildi.");

  // 9 Findings / usability --------------------------------------------------
  s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Sinem (3:45–5:00)" });
  s.addText("We measured what users do – and reported it", { placeholder: "title" });
  who(s, "Sinem", false);
  card(s, 0.6, 1.55, 5.9, 4.8, "usability");
  iconDot(s, I.warn, 0.9, 1.8, 0.8, "usability warning");
  txt(s, "Usability test (NFR-06)", { x: 1.9, y: 1.9, w: 4.4, h: 0.5, fontSize: 18, bold: true, color: C.text2, objectName: "usability title" });
  txt(s, "1 of 3", { x: 0.9, y: 2.85, w: 5.3, h: 1.0, fontSize: 54, bold: true, color: "B4523A", fontFace: THEME.headFontFace, objectName: "usability value" });
  txt(s, "students who had never seen Nook booked and cancelled within 2 minutes (1:30, 2:30, 4:00). Target not met; the cancel step was slow for one participant.",
    { x: 0.9, y: 3.95, w: 5.3, h: 1.6, fontSize: 14, objectName: "usability text" });
  card(s, 6.8, 1.55, 5.9, 4.8, "reviews");
  iconDot(s, I.check, 7.1, 1.8, 0.8, "reviews check");
  txt(s, "Independent reviews", { x: 8.1, y: 1.9, w: 4.4, h: 0.5, fontSize: 18, bold: true, color: C.text2, objectName: "reviews title" });
  txt(s, [
    { text: "Requirement review 1 (AI agent): 14 findings", options: { bullet: true, breakLine: true } },
    { text: "Reviews found 3 rule defects, script injection and a test that could not fail – each reproduced RED, then fixed", options: { bullet: true, breakLine: true } },
    { text: "Review 2 by a classmate: 7 questions → SRS 1.7", options: { bullet: true, breakLine: true } },
    { text: "Independent setup from the guide: ~67 s", options: { bullet: true } },
  ], { x: 7.1, y: 2.85, w: 5.3, h: 3.3, fontSize: 14, paraSpaceAfter: 6, objectName: "reviews list" });
  s.addNotes("[Sinem, ~25 s] I played the client and organised the usability test. Only one of three new users booked and cancelled within two minutes, so NFR-06 is not met, and we report that openly. Independent reviews found real defects behind green tests; each one was first reproduced with a failing test and then fixed.\n\nTürkçe: Müşteriyi ben canlandırdım ve kullanılabilirlik testini düzenledim. Üç yeni kullanıcıdan yalnız biri iki dakikada ayırtıp iptal edebildi; yani NFR-06 karşılanmadı ve bunu açıkça raporluyoruz. Bağımsız incelemeler yeşil testlerin arkasında gerçek hatalar buldu; her biri önce başarısız bir testle gösterildi, sonra düzeltildi.");

  // 11 Lessons -------------------------------------------------------------
  s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Sinem (3:45–5:00)" });
  s.addText("What we would do differently", { placeholder: "title" });
  who(s, "Sinem", false);
  const lessons = [
    ["Talk to the client in week 1", "Our client answers came in writing on 17 Dec, after the rules were built."],
    ["Never merge before the review", "Four PRs skipped it; the policy was right, we did not follow it."],
    ["Test with users earlier", "One usability test at the end left no time to fix the cancel step."],
  ];
  lessons.forEach(([h, b], i) => {
    const y = 1.6 + i * 1.6;
    s.addShape(pres.shapes.OVAL, { x: 0.6, y, w: 0.9, h: 0.9, fill: { color: C.accent1 }, line: { color: C.accent1 }, objectName: "lesson circle " + i });
    txt(s, String(i + 1), { x: 0.6, y: y + 0.12, w: 0.9, h: 0.66, fontSize: 28, bold: true, color: C.background1, align: "center", valign: "middle", objectName: "lesson number " + i });
    txt(s, h, { x: 1.8, y: y + 0.02, w: 10.9, h: 0.45, fontSize: 20, bold: true, color: C.text2, objectName: "lesson title " + i });
    txt(s, b, { x: 1.8, y: y + 0.5, w: 10.9, h: 0.6, fontSize: 15, objectName: "lesson text " + i });
  });
  txt(s, "Open limitations: NFR-06 not met · quota per student, not per group · HTTPS needed in production · no-show tracking deferred",
    { x: 0.6, y: 6.35, w: 12.1, h: 0.45, fontSize: 13, color: "5C8D89", italic: true, objectName: "limitations" });
  s.addNotes("[Sinem, ~15 s] Three lessons: talk to the client in week one, never merge before the review, and test with users early.\n\nTürkçe: Üç ders: müşteriyle ilk hafta konuşun, incelemeden önce asla birleştirmeyin ve kullanıcıyla erken test edin.");

  // Thanks -----------------------------------------------------------------
  s = pres.addSlide({ masterName: "DARK", sectionTitle: "Sinem (3:45–5:00)" });
  s.addText("Thank you", { placeholder: "title" });
  s.addText("Questions welcome", { placeholder: "body" });
  who(s, "Sinem", true);
  txt(s, "github.com/SessizMuezzin/nook (public) · release v1.0.0 · Jira project NOOK", { x: 0.8, y: 5.9, w: 11.7, h: 0.4, fontSize: 14, color: C.accent4, objectName: "closing links" });
  s.addNotes("[Sinem, ~5 s] Thank you. We are happy to answer your questions. (For questions, the backup slides follow.)\n\nTürkçe: Teşekkürler. Sorularınızı memnuniyetle cevaplarız. (Sorular için arkada yedek slaytlar var.)");
  // Backup divider -------------------------------------------------------------
  pres.addSection({ title: "Backup" });
  s = pres.addSlide({ masterName: "DARK", sectionTitle: "Backup" });
  s.addText("Backup slides", { placeholder: "title" });
  s.addText("Only for questions – not part of the 5-minute talk", { placeholder: "body" });
  s.addNotes("Backup slides: open the one that answers the question.\n\nTürkçe: Yedek slaytlar: soruyu cevaplayan slaytı açın.");
  // 10 Team ----------------------------------------------------------------
  s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Backup" });
  s.addText("B1 · Who did what", { placeholder: "title" });
  const team = [
    ["Muhammet Gülden", "Flow keeper", "K-5 cycle · meetings, Jira, merges · most code with Claude · reviewed #27–#29, #36"],
    ["Sinem Işık", "Client liaison", "K-6 cycle · client role and written session · usability test · reviewed 15 PRs"],
    ["Sema Çakıcı", "Pipeline owner", "K-7b cycle · client session record · validation review 2 · reviewed #16–#20, #38"],
    ["Umut Türk", "Requirements keeper", "K-8 cycle · demo · usability observer · setup record · reviewed #9–#15, #30, #37"],
  ];
  team.forEach(([n, r, b], i) => {
    const x = 0.6 + (i % 2) * 6.15, y = 1.55 + Math.floor(i / 2) * 2.45;
    card(s, x, y, 5.95, 2.2, "member " + i);
    iconDot(s, I.user, x + 0.25, y + 0.3, 0.8, n);
    txt(s, n, { x: x + 1.25, y: y + 0.3, w: 4.5, h: 0.4, fontSize: 18, bold: true, color: C.text2, objectName: "member name " + i });
    txt(s, r, { x: x + 1.25, y: y + 0.72, w: 4.5, h: 0.35, fontSize: 13, color: "5C8D89", objectName: "member role " + i });
    txt(s, b, { x: x + 1.25, y: y + 1.12, w: 4.5, h: 0.95, fontSize: 13, objectName: "member work " + i });
  });
  s.addNotes("Contributions counted from GitHub: pull requests and reviews. AI use is declared per work item in docs/process/ai-usage.md: Claude for most code and documents, Gemini for Umut's and Sema's cycles.\n\nTürkçe: Katkılar GitHub'dan sayıldı: PR'lar ve incelemeler. Yapay zekâ kullanımı her iş için docs/process/ai-usage.md'de yazılı: kod ve belgelerin çoğu Claude ile, Umut'un ve Sema'nın döngüleri Gemini ile.");

  // B2 Architecture ----------------------------------------------------------
  const tbl = (s, head, rows, colW, y = 1.55, fs = 13) => s.addTable(
    [head.map((h) => ({ text: h, options: { bold: true, color: C.background1, fill: { color: C.text2 } } })), ...rows.map((r) => r.map((c) => ({ text: c })))],
    { x: 0.6, y, w: 12.1, colW, fontSize: fs, color: C.text1, border: { type: "solid", pt: 0.75, color: "C2DCD6" }, valign: "middle", objectName: "backup table" });
  s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Backup" });
  s.addText("B2 · Architecture and decisions", { placeholder: "title" });
  tbl(s, ["Layer", "Responsibility"], [
    ["web", "HTTP mapping, input validation, errors as problem details"],
    ["service", "transactions, row locks, loading what the rules need"],
    ["domain", "all business rules in plain Java (BookingPolicy, Reservation, TimeSlot)"],
    ["persistence", "Spring Data JPA, Flyway migrations V1–V5, PostgreSQL 17"],
  ], [2.4, 9.7]);
  tbl(s, ["ADR", "Decision", "Why"], [
    ["001", "framework-free domain", "fast, precise unit tests"],
    ["002", "row lock per room", "correct on H2 and PostgreSQL (FI-01)"],
    ["003", "HTTP Basic, bcrypt", "simple; needs HTTPS in production"],
    ["004", "injected clock", "exact time-boundary tests"],
    ["005", "expand-only migrations", "rollback keeps the data"],
  ], [1.2, 4.6, 6.3], 4.1);
  s.addNotes("Spring Boot 4, Java 21, one layered application. Rules are in the domain package without Spring, so they are tested fast.\n\nTürkçe: Spring Boot 4, Java 21, katmanlı tek uygulama. Kurallar Spring'siz domain paketinde, bu yüzden hızlı test ediliyor.");

  // B3 Rollback drill --------------------------------------------------------
  s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Backup" });
  s.addText("B3 · Rollback drill with v1.0.0 (run 50542949852)", { placeholder: "title" });
  tbl(s, ["Step", "Result"], [
    ["1 deploy previous release sha-2ad7368", "healthy after 27 s; a booking is created"],
    ["2 upgrade to v1.0.0", "healthy after 14 s; booking still there"],
    ["3 broken release (wrong database URL)", "health check failed → automatic rollback after 75 s"],
    ["4 manual rollback to sha-2ad7368", "older code starts on the newer schema; booking kept – PASSED"],
  ], [5.6, 6.5], 1.55, 15);
  txt(s, "Why it works: expand-only migrations (ADR-005). Raw log: evidence/operations/rollback-drill-v1.0.0.txt", { x: 0.6, y: 5.3, w: 12.1, h: 0.6, fontSize: 14, color: "5C8D89", objectName: "drill note" });
  s.addNotes("tools/rollback_drill.sh, GitHub workflow rollback-drill.yml.\n\nTürkçe: tools/rollback_drill.sh betiği ve GitHub'daki rollback-drill.yml iş akışı. Eski sürüme dönüş, göçler yalnız genişlettiği için veri kaybetmeden çalışıyor (ADR-005).");

  // B4 Defects ---------------------------------------------------------------
  s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Backup" });
  s.addText("B4 · Defects found behind green tests", { placeholder: "title" });
  tbl(s, ["ID", "Defect", "Found by", "Fix"], [
    ["DEF-07", "undecided lab request blocked the lab forever", "review 1 + code review", "lapse rule SR-22 (cycle 14)"],
    ["DEF-08", "ending early gave quota back", "review 1 + code review", "ENDED_EARLY counts (cycle 15)"],
    ["DEF-09", "4 parallel requests: 720 min > 240 quota", "code review, RED 5/5", "lock the user row (cycle 16)"],
    ["DEF-10", "script injection in the desk view", "code review", "escape all server text"],
    ["DEF-14", "acceptance check green with no test run", "PR review (Sinem)", "fail without test reports"],
  ], [1.4, 4.8, 2.9, 3.0]);
  s.addNotes("All 14 defects with cause and fix: docs/process/defect-log.md.\n\nTürkçe: 14 hatanın tamamı nedeni ve düzeltmesiyle docs/process/defect-log.md'de.");

  // B5 NFR ------------------------------------------------------------------
  s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Backup" });
  s.addText("B5 · Non-functional requirements in v1.0.0", { placeholder: "title" });
  tbl(s, ["NFR", "Target", "Measured", "Status"], [
    ["01 performance", "p95 ≤ 1 s (200 bookings, 100 requests)", "p95 92 ms on the deployed release", "met"],
    ["02 concurrency", "8 parallel → exactly 1 stored, 5/5", "5/5 on H2 and PostgreSQL", "met"],
    ["03 security", "401 anonymous, 403 student on admin", "12/12 and 6/6 endpoints", "met"],
    ["04 deploy / recovery", "≤ 90 s; automatic rollback", "29 s; rollback 75 s", "met"],
    ["05 maintainability", "core coverage ≥ 80 %", "99.2 % / 98.0 %", "met"],
    ["06 usability", "3 of 3 within 2 min", "1 of 3 (1:30, 2:30, 4:00)", "NOT met"],
  ], [2.6, 4.2, 3.9, 1.4]);
  s.addNotes("Sources: CI run 50542493818, usability-test.md.\n\nTürkçe: Kaynaklar: CI koşusu 50542493818 ve usability-test.md.");

  // B6 Demo screenshots -------------------------------------------------------
  s = pres.addSlide({ masterName: "CONTENT", sectionTitle: "Backup" });
  s.addText("B6 · Demo screenshots (if the live demo fails)", { placeholder: "title" });
  [["ui-2-student.png", "Student books"], ["ui-4-lab-pending.png", "Lab request pending"], ["ui-5-desk-approve.png", "Desk approves or rejects"]].forEach(([f, c], i) => {
    const x = 0.6 + i * 4.1;
    s.addImage({ path: path.join(SHOTS, f), x, y: 1.6, w: 3.8, h: 4.2, sizing: { type: "contain", w: 3.8, h: 4.2 }, objectName: "shot " + i, altText: c });
    txt(s, c, { x, y: 5.95, w: 3.8, h: 0.4, fontSize: 14, align: "center", objectName: "shot caption " + i });
  });
  s.addNotes("Use these if the live demo does not work.\n\nTürkçe: Canlı demo çalışmazsa bu ekran görüntülerini kullanın: öğrenci ayırtıyor, lab isteği onay bekliyor, masa onaylıyor/reddediyor.");
  await pres.writeFile({ fileName: OUT });
  await applyTheme(OUT, THEME);
  console.log("wrote", OUT);
})().catch((e) => { console.error(e); process.exit(1); });
