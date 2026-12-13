# Java – Smart Home Simulator

## תרגיל הכנה למבחן: הורשה ותכנות מונחה עצמים

### מטרת הפרויקט

עליכם לפתח סימולטור לניהול בית חכם. בבית מותקנים מכשירים מסוגים שונים, ולכל מכשיר יש מידע בסיסי משותף ופעולות ייחודיות. המערכת תנהל את כל המכשירים יחד, תאפשר להדליק ולכבות אותם ותפעיל כל מכשיר בהתאם לסוגו.

בתרגיל תתרגלו הורשה (`extends`), מחלקות ומתודות מופשטות (`abstract`), הרשאות גישה (`private`, `public`), בנאים ו־`super`, דריסת מתודות (`@Override`), פולימורפיזם, שימוש ב־`final` על מחלקות ומתודות ושרשור setters בסגנון Builder.

---

## 1. היררכיית המחלקות

```mermaid
classDiagram
    Device <|-- SmartLight
    Device <|-- Thermostat
    Device <|-- SecurityCamera
    Device <|-- SmartLock
    SmartLight <|-- RGBLight

    class Device {
        <<abstract>>
        -int nextId$
        -int id
        -String name
        -boolean poweredOn
        +getId() int
        +getName() String
        +isPoweredOn() boolean
        +turnOn() void
        +turnOff() void
        +operate()* void
        +toString() String
    }
    class SmartLight {
        -int brightness
        -int temperature
        +setBrightness(int value) SmartLight
        +setTemperature(int value) SmartLight
        +operate() void
        +toString() String
    }
    class RGBLight {
        -String color
        +setColor(String color) RGBLight
        +operate() void
        +toString() String
    }
    class Thermostat {
        -int targetTemperature
        +setTargetTemperature(int value) void
        +operate() void
        +toString() String
    }
    class SecurityCamera {
        -boolean nightVision
        +setNightVision(boolean enabled) void
        +operate() void
        +toString() String
    }
    class SmartLock {
        <<final>>
        -boolean locked
        +lock() void
        +unlock() void
        +operate() void
        +toString() String
    }
```

**מקרא:** `+` מציין `public`, הסימן `-` מציין `private`, הסימן `$` מציין `static`, והסימן `*` מציין מתודה מופשטת. המחלקה `SmartLock` היא `final`. המתודות `turnOn()`, `turnOff()` ו־`isPoweredOn()` של `Device` הן `final`.

---

## 2. מחלקת האב – Device

מחלקה מופשטת המייצגת מכשיר כללי בבית החכם. אין ליצור ממנה אובייקטים ישירות.

### תכונות

| תכונה | טיפוס | תיאור |
|---|---|---|
| `nextId` | `static int` | מונה משותף לכל המכשירים. מתחיל ב־1000 |
| `id` | `int` | מזהה ייחודי הניתן אוטומטית בעת יצירת מכשיר |
| `name` | `String` | שם המכשיר |
| `poweredOn` | `boolean` | האם המכשיר מופעל. ברירת המחדל היא `false` |

כל התכונות יוגדרו כ־`private`.

### בנאי

```java
public Device(String name)
```

הבנאי יקבל את שם המכשיר, יקצה לו מזהה אוטומטי ויעדכן את המונה עבור המכשיר הבא. אין לקבל את המזהה כפרמטר.

### מתודות

| חתימה | דרישה |
|---|---|
| `public int getId()` | החזרת המזהה |
| `public String getName()` | החזרת השם |
| `public final boolean isPoweredOn()` | החזרת מצב ההפעלה |
| `public final void turnOn()` | שינוי מצב ההפעלה ל־`true` |
| `public final void turnOff()` | שינוי מצב ההפעלה ל־`false` |
| `public abstract void operate()` | כל סוג מכשיר יממש את הפעולה בדרך שונה |
| `public String toString()` | החזרת מחרוזת הכוללת מזהה, שם ומצב הפעלה |

אין להוסיף setter למזהה או למצב ההפעלה. שינוי מצב ההפעלה יתבצע רק באמצעות `turnOn()` ו־`turnOff()`.

---

## 3. SmartLight – תאורה חכמה

יורשת ישירות מ־`Device`.

### תכונות פרטיות

| תכונה | טיפוס | ברירת מחדל | ערכים תקינים |
|---|---|---|---|
| `brightness` | `int` | 50 | 0–100 (כולל) |
| `temperature` | `int` | 3000 | 2700–6500 (כולל, בקלווין) |

### בנאי ומתודות

```java
public SmartLight(String name)
public SmartLight setBrightness(int value)
public SmartLight setTemperature(int value)
```

- הבנאי יקרא לבנאי של מחלקת האב.
- כל setter יעדכן את התכונה המתאימה רק אם הערך תקין. אם אינו תקין, הערך הקודם יישמר.
- שני ה־setters יחזירו את האובייקט הנוכחי (`this`), גם כאשר הערך אינו תקין, כדי לאפשר שרשור פעולות.
- דרסו את `operate()` כך שתדפיס את שם המכשיר, עוצמת התאורה וטמפרטורת הצבע.
- דרסו את `toString()` כך שתוסיף את התכונות הייחודיות למידע המתקבל ממחלקת האב.

### דוגמה לשימוש בשרשור (Builder Setter)

```java
SmartLight light = new SmartLight("Living Room Light")
        .setBrightness(80)
        .setTemperature(4000);
```

---

## 4. RGBLight – תאורה צבעונית

יורשת מ־`SmartLight`, ולא ישירות מ־`Device`.

### תכונה פרטית

| תכונה | טיפוס | ברירת מחדל |
|---|---|---|
| `color` | `String` | `White` |

### בנאי ומתודות

```java
public RGBLight(String name)
public RGBLight setColor(String color)
```

- `setColor()` תשנה את הצבע ותחזיר את האובייקט הנוכחי. ניתן להניח שנמסר שם צבע תקין.
- דרסו את `operate()`. הפעילו תחילה את המימוש של `SmartLight` באמצעות `super.operate()`, ולאחר מכן הדפיסו את הצבע.
- דרסו את `toString()` והוסיפו את הצבע למידע של מחלקת האב.
- אין להגדיר מחדש את `brightness` או `temperature`. יש להשתמש במתודות שהתקבלו בהורשה.

דוגמה:

```java
RGBLight rgb = new RGBLight("Gaming Room Light");
rgb.setColor("Blue");
rgb.setBrightness(90).setTemperature(3500);
```

---

## 5. Thermostat – בקר טמפרטורה

יורשת ישירות מ־`Device`.

### תכונה פרטית

| תכונה | טיפוס | ברירת מחדל |
|---|---|---|
| `targetTemperature` | `int` | 22 |

### בנאי ומתודות

```java
public Thermostat(String name)
public void setTargetTemperature(int value)
```

- ניתן לקבוע טמפרטורה בטווח 16–30 מעלות, כולל. ערך לא תקין לא ישנה את הטמפרטורה הקודמת.
- דרסו את `operate()` כך שתדפיס שהמכשיר מווסת את הטמפרטורה לטמפרטורת היעד.
- דרסו את `toString()` והוסיפו את טמפרטורת היעד.

---

## 6. SecurityCamera – מצלמת אבטחה

יורשת ישירות מ־`Device`.

### תכונה פרטית

| תכונה | טיפוס | ברירת מחדל |
|---|---|---|
| `nightVision` | `boolean` | `false` |

### בנאי ומתודות

```java
public SecurityCamera(String name)
public void setNightVision(boolean enabled)
```

- דרסו את `operate()` כך שתדפיס שהמצלמה מקליטה, כולל מצב ראיית הלילה.
- דרסו את `toString()` והוסיפו את מצב ראיית הלילה.

---

## 7. SmartLock – מנעול חכם

יורשת ישירות מ־`Device`. יש להגדיר מחלקה זו כ־`final`, כך שלא יהיה ניתן ליצור מחלקה שיורשת ממנה.

### תכונה פרטית

| תכונה | טיפוס | ברירת מחדל |
|---|---|---|
| `locked` | `boolean` | `true` |

### בנאי ומתודות

```java
public SmartLock(String name)
public void lock()
public void unlock()
```

- `lock()` תנעל את המנעול ו־`unlock()` תפתח אותו. לצורך הסימולציה פעולות אלה מותרות גם כשהמכשיר כבוי.
- דרסו את `operate()` כך שתדפיס את מצב הנעילה הנוכחי.
- דרסו את `toString()` והוסיפו את מצב הנעילה.

---

## 8. SmartHomeManager – ניהול המערכת

צרו מחלקה בשם `SmartHomeManager`, אשר אינה יורשת מאף אחת ממחלקות המכשירים.

### א. יצירת מכשירים

ממשו מתודה:

```java
private Device[] generateDevices()
```

המתודה תיצור ותחזיר מערך אחד מסוג `Device[]`, המכיל עשרה מכשירים בסדר המופיע בטבלה. תחילה הגדירו את מאפייניהם בהתאם לנתונים, אך השאירו את כולם כבויים.

| אינדקס | סוג | שם | הגדרות |
|---:|---|---|---|
| 0 | `SmartLight` | Living Room Light | Brightness: 80, Temperature: 4000 |
| 1 | `SmartLight` | Kitchen Light | Brightness: 60, Temperature: 5000 |
| 2 | `RGBLight` | Gaming Room Light | Brightness: 90, Temperature: 3500, Color: Blue |
| 3 | `RGBLight` | Bedroom Light | Brightness: 30, Temperature: 2700, Color: Purple |
| 4 | `Thermostat` | Living Room AC | Target: 24 |
| 5 | `Thermostat` | Bedroom AC | Target: 20 |
| 6 | `SecurityCamera` | Entrance Camera | Night Vision: true |
| 7 | `SecurityCamera` | Garden Camera | Night Vision: false |
| 8 | `SmartLock` | Front Door | Locked |
| 9 | `SmartLock` | Back Door | Unlocked |

השתמשו בשרשור setters לפחות פעמיים בעת יצירת המכשירים. את ההגדרות הייחודיות לכל סוג ניתן לקבוע לפני הכנסתו למערך.

### ב. מתודות לניהול המכשירים

```java
public void printDevices(Device[] devices)
public void operateActiveDevices(Device[] devices)
public int countActiveDevices(Device[] devices)
public void turnOffAllDevices(Device[] devices)
public void start()
```

| מתודה | דרישה |
|---|---|
| `printDevices` | מעבר על המערך והדפסת כל המכשירים באמצעות `toString()` |
| `operateActiveDevices` | מעבר על המערך והפעלת `operate()` רק עבור מכשירים דולקים |
| `countActiveDevices` | החזרת מספר המכשירים הדולקים |
| `turnOffAllDevices` | כיבוי כל המכשירים במערך |

**דרישה מרכזית:** בארבע המתודות לניהול המערך, יש להשתמש במשתנים מסוג `Device` ובפולימורפיזם. אין להשתמש ב־`instanceof`, בהמרת טיפוסים (casting), בבדיקת שם המחלקה או ב־`switch` לפי סוג המכשיר כדי לבחור איזו פעולה להפעיל.

### ג. הרצת התוכנית

במתודה `start()` בצעו את הפעולות הבאות, לפי הסדר:

1. צרו את מערך המכשירים באמצעות `generateDevices()`.
2. הדפיסו את כל המכשירים.
3. הדליקו את המכשירים באינדקסים 0, 2, 4, 6 ו־9.
4. הדפיסו את מספר המכשירים הדולקים (אמור להיות 5).
5. הפעילו את `operateActiveDevices()`.
6. כבו את המכשיר באינדקס 2. הדפיסו שוב את מספר המכשירים הדולקים (אמור להיות 4).
7. כבו את כל המכשירים והדפיסו את מספר המכשירים הדולקים (אמור להיות 0).
8. הדפיסו שוב את כל המכשירים כדי לוודא שמצבם השתנה.

צרו מחלקה נוספת בשם `Main` עם המתודה `main`, אשר תיצור אובייקט מסוג `SmartHomeManager` ותקרא ל־`start()`.

---

## 9. פלט לדוגמה

דוגמה לחלק הראשון של הדפסת המכשירים (אין חובה להשתמש בעיצוב זהה):

```text
#1000 | Living Room Light  | OFF | Brightness: 80% | Temperature: 4000K
#1001 | Kitchen Light      | OFF | Brightness: 60% | Temperature: 5000K
#1002 | Gaming Room Light  | OFF | Brightness: 90% | Temperature: 3500K | Color: Blue
...
#1009 | Back Door          | OFF | Unlocked
```

לאחר הדלקת חמשת המכשירים, פלט אפשרי:

```text
Active devices: 5

Operating active devices:
Living Room Light: Lighting at 80%, 4000K
Gaming Room Light: Lighting at 90%, 3500K
Gaming Room Light: Color is Blue
Living Room AC: Regulating temperature to 24 C
Entrance Camera: Recording (Night Vision: ON)
Back Door: Unlocked

Active devices: 4
Active devices: 0
```

---

## 10. בדיקות עצמיות לפני הגשה

- [ ] לכל עשרת המכשירים מזהה ייחודי, כולל מכשירים מסוגים שונים.
- [ ] כל תכונות המחלקות הן `private` ואין שכפול של תכונות שהתקבלו בהורשה.
- [ ] כל המכשירים כבויים מיד לאחר יצירתם.
- [ ] מתודות ההדלקה והכיבוי אינן ניתנות לדריסה.
- [ ] שרשור setters משנה את שתי התכונות של `SmartLight` ומחזיר את אותו אובייקט.
- [ ] ערך לא תקין, למשל `setBrightness(150)` או `setTargetTemperature(40)`, אינו משנה את הערך הקודם.
- [ ] `RGBLight` מציג את המידע של `Device`, של `SmartLight` ואת הצבע שלו, ללא שכפול קוד מיותר.
- [ ] הפעלת `operateActiveDevices()` אינה מפעילה מכשירים כבויים, והמתודה הנכונה מופעלת לכל סוג מכשיר.
- [ ] לאחר כיבוי כל המכשירים, `countActiveDevices()` מחזירה 0.
- [ ] התוכנית מתקמפלת ורצה ללא שגיאות.

---

## 11. שאלות הכנה למבחן

עבור כל קטע קוד, קבעו האם הוא מתקמפל. אם כן, הסבירו מה יקרה בזמן הריצה. אם לא, הסבירו את הסיבה. אין להשאיר בקוד הפרויקט קטעים שאינם מתקמפלים.

### שאלה 1

```java
Device d = new Device("Test");
```

### שאלה 2

```java
Device d = new RGBLight("Desk Light");
d.turnOn();
d.operate();
```

### שאלה 3

```java
Device d = new SmartLight("Desk Light");
d.setBrightness(70);
```

### שאלה 4

```java
SmartLight light = new RGBLight("Desk Light");
light.setColor("Red");
```

### שאלה 5

```java
public class AdvancedLock extends SmartLock {
    public AdvancedLock(String name) {
        super(name);
    }
}
```

### שאלה 6

הוסיפו באופן זמני את המתודה הבאה למחלקה `SmartLight`:

```java
@Override
public void turnOn() {
    System.out.println("Light is on");
}
```

### שאלה 7

הוסיפו באופן זמני את המתודה הבאה למחלקה `RGBLight`:

```java
public void resetBrightness() {
    brightness = 50;
}
```

כיצד ניתן להשיג את אותה התוצאה בצורה חוקית, מבלי לשנות את הרשאות הגישה של התכונה?

### שאלה 8

```java
RGBLight rgb = new RGBLight("Desk Light");
rgb.setBrightness(80).setColor("Green");
```

התייחסו לטיפוס המוחזר מהמתודה `setBrightness()` ולמשמעותו עבור המשך השרשור.

### שאלות הבנה נוספות

- מה ההבדל בין מחלקה `abstract` למחלקה `final`?
- מה ההבדל בין מתודה `abstract` למתודה `final`?
- מה יקרה אם נוסיף סוג מכשיר חדש שיורש מ־`Device`, מבלי לממש את `operate()` ומבלי להגדיר אותו כ־`abstract`?
- האם הסרת `@Override` מעל מימוש תקין של `operate()` מבטלת את הדריסה? מה היתרון בשימוש באנוטציה?
- האם נצטרך לשנות את `operateActiveDevices()` אם נוסיף סוג מכשיר חדש? נמקו.
- מה ההבדל בין setter רגיל לבין setter שמחזיר `this`?

---

## 12. הנחיות הגשה

- כל מחלקה תיכתב בקובץ Java נפרד.
- השתמשו בבנאים, ב־`super` וב־`@Override` במקומות המתאימים.
- השתמשו ב־`super.toString()` כדי להימנע משכפול המידע המשותף.
- השתמשו במערכים ובלולאות. אין צורך ב־`ArrayList`, ב־interfaces, בספריות חיצוניות או בממשק גרפי.
- צרפו את קוד המקור ותשובות לשאלות ההכנה למבחן.

**בהצלחה!**
