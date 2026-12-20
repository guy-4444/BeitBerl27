# תרגיל כיתה 11: כפתור חכם (Smart Button)

**זמן מומלץ: 20 דקות**

בתרגיל זה תפתחו מערכת שבה לחיצה על כפתור מפעילה מכשירים חכמים. כל מכשיר יגיב ללחיצה בדרך משלו, מבלי שהכפתור יצטרך לדעת באיזה סוג מכשיר מדובר.

## חלק א' - כפתור ומכשירים חכמים

### 1. הממשק `Clickable`

צרו ממשק המכיל את הפעולה `onClick()`. הפעולה אינה מקבלת פרמטרים ואינה מחזירה ערך.

### 2. המחלקה `Button`

המחלקה מייצגת כפתור חכם.

- `setListener(Clickable listener)` - רושמת אובייקט שיקבל הודעה על לחיצה.
- `click()` - אם קיים אובייקט רשום, מפעילה את הפעולה `onClick()` שלו.
- אם לא נרשם אובייקט לכפתור, לחיצה לא תגרום לשגיאה.

### 3. המחלקה `SmartLight`

המחלקה מייצגת מנורה חכמה ומממשת את `Clickable`.

- במצב ההתחלתי המנורה כבויה.
- בכל לחיצה המנורה מחליפה את מצבה בין דלוק לכבוי ומדפיסה את המצב החדש.
- הפעולה `connect(Button button)` מחברת את המנורה לכפתור הנתון.

### 4. המחלקה `SmartAlarm`

המחלקה מייצגת אזעקה חכמה ומממשת את `Clickable`.

- המחלקה שומרת את מספר הלחיצות שהתקבלו מאז יצירת האובייקט.
- בכל לחיצה מגדילה את המונה ומדפיסה הודעה הכוללת את מספר הלחיצות.
- הפעולה `connect(Button button)` מחברת את האזעקה לכפתור הנתון.

### 5. בדיקת המימוש

הריצו את הקוד הבא מתוך מחלקת ה-Main שלכם:

```java
Button b1 = new Button();
Button b2 = new Button();

SmartLight light = new SmartLight();
SmartAlarm alarm = new SmartAlarm();

light.connect(b1);
alarm.connect(b2);

b1.click();
b2.click();
b1.click();
b2.click();
b2.click();
```

פלט צפוי:

```text
Light is ON
Alarm! Count: 1
Light is OFF
Alarm! Count: 2
Alarm! Count: 3
```

## חלק ב' - מספר מכשירים על כפתור אחד

כעת נרצה שכפתור אחד יוכל להודיע למספר מכשירים על אותה לחיצה.

שדרגו את המחלקה `Button`:

1. אפשרו לכפתור לשמור עד חמישה מאזינים באמצעות מערך של אובייקטים מסוג `Clickable`.
2. החליפו את הפעולה `setListener` בפעולה `addListener(Clickable listener)`, המוסיפה מאזין למערך מבלי למחוק מאזינים קיימים.
3. אם המערך מלא, אין להוסיף מאזין נוסף. יש להדפיס את ההודעה `Button is full`.
4. שנו את הפעולה `click()` כך שתדווח לכל המאזינים הרשומים, לפי סדר הרישום שלהם.
5. עדכנו את הפעולה `connect()` בכל אחד מהמכשירים בהתאם לשינוי.

### בדיקת המימוש

```java
Button button = new Button();

SmartLight light = new SmartLight();
SmartAlarm alarm = new SmartAlarm();

light.connect(button);
alarm.connect(button);

button.click();
button.click();
```

פלט צפוי:

```text
Light is ON
Alarm! Count: 1
Light is OFF
Alarm! Count: 2
```

## בונוס

הוסיפו מחלקה `SmartDoor` המייצגת דלת חכמה.

- הדלת סגורה במצב ההתחלתי.
- בכל לחיצה הדלת נפתחת אם היא סגורה, ונסגרת אם היא פתוחה.
- בכל שינוי יש להדפיס `Door is OPEN` או `Door is CLOSED`, בהתאם למצב.
- אפשרו לחבר את הדלת לכפתור באותה הדרך שבה מחברים את יתר המכשירים.

בדקו שמנורה, אזעקה ודלת יכולות להיות מחוברות לאותו כפתור וכולן מגיבות ללחיצה אחת.

**אין לשנות את המחלקה `Button` לצורך הוספת הדלת.**

## הנחיות

- יש להגדיר את השדות כ-`private`.
- אין להשתמש ב-`instanceof`, בהמרות טיפוסים או בבדיקת סוג המכשיר בתוך המחלקה `Button`.
- אין להשתמש ב-`ArrayList`. בחלק ב' השתמשו במערך רגיל.
- אין צורך ב-`Timer` או ב-`Thread`.


---

## חלק ג' - אתגר למתקדמים (למי שסיים)

**זמן מומלץ נוסף: 15–20 דקות**

במערכת הקיימת ניתן לחבר מספר מכשירים לכפתור אחד. כעת נרצה לתמוך בשינויים בחיבורים בזמן הריצה של התוכנית.

### 1. ניהול מאזינים

שדרגו את המחלקה `Button`:

- אין לאפשר רישום של אותו אובייקט יותר מפעם אחת לאותו כפתור. במקרה של רישום כפול, אין לבצע פעולה.
- הוסיפו פעולה בשם `removeListener(Clickable listener)` המנתקת מאזין מהכפתור.
- אם המאזין אינו רשום, אין לבצע פעולה ואין לזרוק שגיאה.
- לאחר הסרת מאזין, ניתן להוסיף מאזין אחר במקומו.
- יש לשמור על סדר הרישום של יתר המאזינים. מאזין שנרשם מחדש יתווסף בסוף סדר הרישום.

### 2. חיבור מכשיר למספר כפתורים

הוסיפו לכל אחת ממחלקות המכשירים פעולה בשם `disconnect(Button button)` המנתקת את המכשיר מהכפתור הנתון בלבד.

מכשיר יכול להיות מחובר למספר כפתורים במקביל. ניתוק מכפתור אחד אינו משפיע על החיבורים לכפתורים אחרים.

שימו לב: מצב המכשיר ומונה הלחיצות שייכים לאובייקט עצמו, ולא לכפתור שמפעיל אותו.

#### בדיקת המימוש

```java
Button b1 = new Button();
Button b2 = new Button();

SmartLight light = new SmartLight();
SmartAlarm alarm = new SmartAlarm();

light.connect(b1);
alarm.connect(b1);
light.connect(b2);
light.connect(b1); // Duplicate registration

b1.click();
b2.click();

light.disconnect(b1);
b1.click();
b2.click();

light.connect(b1);
b1.click();

alarm.disconnect(b1);
alarm.disconnect(b1);
b1.click();
```

פלט צפוי:

```text
Light is ON
Alarm! Count: 1
Light is OFF
Alarm! Count: 2
Light is ON
Alarm! Count: 3
Light is OFF
Light is ON
```

בדקו גם מה קורה כאשר כפתור מכיל חמישה מאזינים, מסירים אחד מהם ולאחר מכן מוסיפים מאזין חדש.

### 3. אתגר נוסף - סצנה חכמה (Smart Scene)

בבית חכם ניתן להגדיר סצנה שמפעילה כמה מכשירים יחד, למשל סצנת יציאה מהבית.

צרו מחלקה `SmartScene` המממשת את הממשק `Clickable`:

- הסצנה יכולה להכיל עד שלושה מכשירים מסוג `Clickable`.
- הפעולה `addDevice(Clickable device)` מוסיפה מכשיר לסצנה. אם הוא כבר קיים או שהסצנה מלאה, אין להוסיף אותו.
- הפעולה `connect(Button button)` מחברת את הסצנה לכפתור.
- הפעולה `disconnect(Button button)` מנתקת את הסצנה מהכפתור.
- בעת קבלת לחיצה, הסצנה מעבירה את ההודעה לכל המכשירים הרשומים בה לפי סדר הרישום.

מנקודת המבט של הכפתור, הסצנה היא מאזין אחד בלבד, גם אם היא מכילה מספר מכשירים.

אין צורך לתמוך בסצנות בתוך סצנות.

#### בדיקת המימוש

```java
Button button = new Button();

SmartLight light = new SmartLight();
SmartAlarm alarm = new SmartAlarm();

SmartScene scene = new SmartScene();
scene.addDevice(light);
scene.addDevice(alarm);
scene.connect(button);

button.click();
button.click();
```

פלט צפוי:

```text
Light is ON
Alarm! Count: 1
Light is OFF
Alarm! Count: 2
```

**אין לשנות את הממשק `Clickable` או את המחלקה `Button` לצורך הוספת המחלקה `SmartScene`.**

גם בחלק זה יש להשתמש במערכים רגילים בלבד.
