const dayHeader = document.getElementById("dayHeader");
const calendarBody = document.getElementById('calendar-body')
const monthList = ["01月", "02月","03月","04月","05月","06月","07月","08月","09月","10月","11月","12月"];
const eventList = document.getElementById("eventList");

const periodEvents = [
  {title: "前期授業開始", start: new Date(2026, 3, 13), end: new Date(2026, 3, 13), type: "event"},
  {title: "1年合宿", start: new Date(2026, 3, 16), end: new Date(2026, 3, 17), type: "holiday"},
  {title: "昭和の日", start: new Date(2026, 3, 29), end: new Date(2026, 3, 29), type: "holiday"},
  {title: "休み", start: new Date(2026, 4, 4), end: new Date(2026, 4, 5), type: "holiday"},
  {title: "サーティファい情報処理3級", start: new Date(2026, 4, 29), end: new Date(2026, 4, 29), type: "test"},
  {title: "球技大会", start: new Date(2026, 5, 2), end: new Date(2026, 5, 5), type: "event"},
  {title: "球技大会", start: new Date(2026, 5, 9), end: new Date(2026, 5, 12), type: "event"},
  {title: "サーティファい情報処理2級1部", start: new Date(2026, 5, 26), end: new Date(2026, 5, 26), type: "test"},
  {title: "夏休み", start: new Date(2026, 6, 13), end: new Date(2026, 7, 30), type: "holiday"},
  {title: "ボウリング大会", start: new Date(2026, 7, 27), end: new Date(2026, 7, 28), type: "event"},
  {title: "休み", start: new Date(2026, 8, 21), end: new Date(2026, 8, 23), type: "holiday"},
  {title: "前期末試験", start: new Date(2026, 8, 24), end: new Date(2026, 8, 25), type: "test"},
  {title: "就職集中講座", start: new Date(2026, 9, 7), end: new Date(2026, 9, 7), type: "holiday"},
  {title: "理工祭（準備）", start: new Date(2026, 9, 22), end: new Date(2026, 9, 23), type: "event"},
  {title: "理工祭（本祭）", start: new Date(2026, 9, 24), end: new Date(2026, 9, 25), type: "event"},
  {title: "休み", start: new Date(2026, 9, 27), end: new Date(2026, 10, 3), type: "holiday"},
  {title: "スポーツ大会", start: new Date(2026, 11, 1), end: new Date(2026, 11, 1), type: "event"},
  {title: "冬休み", start: new Date(2026, 11, 21), end: new Date(2027, 0, 4), type: "holiday"},
  {title: "成人の日", start: new Date(2027, 0, 11), end: new Date(2027, 0, 11), type: "holiday"},
  {title: "建国記念日", start: new Date(2027, 1, 11), end: new Date(2027, 1, 11), type: "holiday"},
  {title: "期末試験", start: new Date(2027, 1, 16), end: new Date(2027, 1, 17), type: "test"},
  {title: "休み", start: new Date(2027, 1, 18), end: new Date(2027, 2, 30), type: "holiday"},
  {title: "オリエンテーション", start: new Date(2027, 2, 31), end: new Date(2027, 2, 31), type: "event"}
]

if (!localStorage.getItem('eventsJSON')) {
  localStorage.setItem('eventsJSON', JSON.stringify(periodEvents));
}

function getStoredEvents() {
  const jsonString = localStorage.getItem('eventsJSON');
  const rawEvents = JSON.parse(jsonString);
  const restoredEvents = [];

  for (let i = 0; i < rawEvents.length; i++) {
    const ev = rawEvents[i];
    restoredEvents.push({
      title: ev.title,
      start: new Date(ev.start),
      end: new Date(ev.end),
      type: ev.type
    });
  }

  return restoredEvents;
}

let thisDate = new Date;
let thisYear = thisDate.getFullYear();
let thisMonth = thisDate.getMonth();
generateCalendar();

function generateCalendar(){
  let start = new Date(thisYear, thisMonth, 1);
  const startDay = start.getDay();
  dayHeader.textContent = thisYear + "年 " + monthList[thisMonth];

  let end = new Date(thisYear, thisMonth+1, 0).getDate();

  let date = 1
  for (i = 0; i<6; i++){
    const row = document.createElement('tr');
    for (j = 0; j < 7; j++){
      if (date > end) break
      if (i == 0 && j < startDay){
        cell = document.createElement('td');
        cell.textContent = "";
        cell.id = "blank"
        row.append(cell);
      } else {
        
        cell = document.createElement('td');
        cell.textContent = date>end? "" : date;
        cell.id = date;

        if (thisDate.getFullYear() == thisYear && thisDate.getMonth() == thisMonth && thisDate.getDate() == date){
          cell.classList.add("today");
        }


        row.append(cell);
        date++;
      }
      
    }
    
    calendarBody.append(row);
  }

  addEvents(getStoredEvents());
}

function prev(){
  if (thisMonth == 3 && thisYear == 2026) return;
  
  thisMonth--;
  if (thisMonth < 0){
    thisMonth = 11;
    thisYear--;
  }

  calendarBody.innerHTML = null;
  generateCalendar()
}

function next(){
  if (thisMonth == 2 && thisYear == 2027) return;
  
  thisMonth++;
  if (thisMonth > 11){
    thisMonth = 0;
    thisYear++;
  }
  
  calendarBody.innerHTML = null;
  generateCalendar()
}

function addEvents(events){
  eventList.innerHTML = null;

  for (let i = 0; i < events.length; i++){
    const relevant = events[i];
    let d = new Date(relevant.start);
    const evEnd = relevant.end;

    while (d <= evEnd){
      if (d.getMonth() == thisMonth && d.getFullYear() == thisYear){
        const alter = document.getElementById(d.getDate());
        if (alter) alter.classList.add(relevant.type);
      }
      
      d.setDate(d.getDate() + 1);
    }

    if (
      (relevant.start.getFullYear() == thisYear || relevant.end.getFullYear() == thisYear) && 
      (relevant.start.getMonth() == thisMonth || relevant.end.getMonth() == thisMonth)){
      const child = document.createElement('li');
      const eventStartString = relevant.start.getFullYear() + "年" + monthList[relevant.start.getMonth()] + relevant.start.getDate() + "日";
      const eventEndString = relevant.end.getFullYear() + "年" + monthList[relevant.end.getMonth()] + relevant.end.getDate() + "日";
      
      if (relevant.start.getTime() != relevant.end.getTime()) {
        child.textContent = relevant.title + "：" + eventStartString + " ～ " + eventEndString;
      } else {
        child.textContent = relevant.title + "：" + eventStartString;
      }
      child.classList.add(relevant.type);
      eventList.append(child);
    }
  }
}

function isValidDate(dateString) {
  const regex = /^\d{4}-\d{2}-\d{2}$/;
  return regex.test(dateString);
}

function newEvent(name, begin, over, category){
  if (isValidDate(begin) == false || isValidDate(over) == false) {
    alert("日付に誤りがあります");
    return;
  }
  
  periodEvents.push({
    title: name,
    start: new Date(begin),
    end: new Date(over),
    type: category
  })

  localStorage.setItem('eventsJSON', JSON.stringify(periodEvents));
  addEvents(getStoredEvents());
  //console.log(name, begin, over, category);
}