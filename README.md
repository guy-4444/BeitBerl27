# הכנה לבחינה – Java

הקובץ מכיל שני תרגילים עצמאיים:

1. ממשקים, הורשה, מחלקות אבסטרקטיות ופולימורפיזם.
2. חריגות וטיפול בשגיאות.

מומלץ לפתור לפי הסדר. בסוף התרגיל הראשון יש הרחבה המשלבת את שני הנושאים. אין צורך להשתמש ברשימות דינמיות, במחלקות אנונימיות או ב-Lambda.

---

# תרגיל 1 – ממשקים (Interfaces)

## מערכת לניהול ציוד חכם במחסן – Smart Warehouse

**משך מומלץ:** 45–60 דקות.

במחסן קיימים סוגים שונים של ציוד. חלקם מכניים, חלקם יכולים להתחבר לרשת וחלקם תומכים גם בניטור. עליכם לפתח מערכת שתנהל את הציוד ותפעיל אותו בהתאם ליכולותיו.

## חלק א׳ – הממשקים

צרו שלושה ממשקים בהתאם למפרט הבא.

### 1. הממשק `Connectable`

| מתודה | סוג | דרישה |
| --- | --- | --- |
| `void connect(String network)` | abstract | חיבור לרשת |
| `void status()` | default | הדפסת `Connection status` |
| `String getStatusMessage()` | private | החזרת המחרוזת `Connection status` |

מתודת ברירת המחדל `status()` חייבת להשתמש במתודה הפרטית `getStatusMessage()` כדי לקבל את הטקסט להדפסה.

### 2. הממשק `WirelessConnectable`

הממשק יורש את `Connectable`.

| מתודה | סוג | דרישה |
| --- | --- | --- |
| `void connectWireless(String network)` | abstract | חיבור אלחוטי לרשת |
| `void connect(String network)` | default | קריאה ל-`connectWireless(network)` |
| `void status()` | default | הפעלת מימוש ברירת המחדל של ממשק האב ולאחר מכן הדפסת `Wireless connection` |

אין לשכפל את המימוש של `status()` מממשק האב. השתמשו במימוש הקיים.

### 3. הממשק `Monitorable`

| מתודה | סוג | דרישה |
| --- | --- | --- |
| `int getSignalStrength()` | abstract | החזרת עוצמת האות, בין 0 ל-100 |
| `void status()` | default | הדפסת עוצמת האות באמצעות `getSignalStrength()` |

דוגמת פלט עבור עוצמת אות 80:

```text
Signal strength: 80%
```

---

## חלק ב׳ – המחלקות

### המחלקה האבסטרקטית `Equipment`

| משתנה מופע | טיפוס |
| --- | --- |
| `id` | `int` |
| `name` | `String` |

- כתבו בנאי המקבל מזהה ושם.
- כל משתני המופע יהיו פרטיים.
- הוסיפו getters.
- הגדירו מתודה אבסטרקטית `public abstract void work()`.
- הגדירו מתודה רגילה `public void status()` שמדפיסה מזהה ושם.

דוגמה:

```text
Equipment: 103 - Wireless robot
```

### מחלקות קונקרטיות

צרו את ארבע המחלקות הבאות. הקפידו בדיוק על קשרי ההורשה והמימוש המפורטים בטבלה.

| מחלקה | יורשת | מממשת |
| --- | --- | --- |
| `ManualCart` | `Equipment` | — |
| `WiredScanner` | `Equipment` | `Connectable` |
| `WirelessRobot` | `Equipment` | `WirelessConnectable`, `Monitorable` |
| `ControlStation` | — | `WirelessConnectable`, `Monitorable` |

שלוש המחלקות שיורשות מ-`Equipment` יקבלו בבנאי את המזהה והשם, ויממשו את `work()` באמצעות הדפסת הודעה מתאימה:

| מחלקה | פלט של `work()` |
| --- | --- |
| `ManualCart` | `Moving boxes manually` |
| `WiredScanner` | `Scanning inventory` |
| `WirelessRobot` | `Moving boxes automatically` |

**דרישות נוספות:**

- `WiredScanner`: בעת חיבור לרשת תדפיס `Wired: WarehouseNet` (כאשר WarehouseNet הוא שם הרשת שנשלח למתודה).
- `WirelessRobot`: בבנאי תקבל גם את עוצמת האות. בעת חיבור אלחוטי תדפיס `Wireless robot: connected to WarehouseNet`.
- `ControlStation`: בבנאי תקבל את עוצמת האות בלבד. בעת חיבור אלחוטי תדפיס `Control station: connected to WarehouseNet`.
- בשתי המחלקות שמממשות את `WirelessConnectable`, אל תדרסו את `connect()`. השתמשו במימוש ברירת המחדל של הממשק.
- בשתי המחלקות שמממשות את `Monitorable`, ערך עוצמת האות יישמר במשתנה מופע פרטי. הניחו שהערך שנשלח לבנאי תקין.

### אתגר – התנגשות בין מתודות בעלות מימוש

1. בדקו האם `WirelessRobot` מתקמפלת בלי להגדיר בתוכה את `status()`.
2. בדקו האם `ControlStation` מתקמפלת בלי להגדיר בתוכה את `status()`.
3. ב-`ControlStation`, פתרו את הבעיה כך שקריאה ל-`status()` תפעיל את מימושי ברירת המחדל של שני הממשקים שהיא מממשת, בסדר הבא: `WirelessConnectable` ואז `Monitorable`.

אין להעתיק את שורות ההדפסה מתוך הממשקים אל המחלקה.

---

## חלק ג׳ – המחלקה `WarehouseProgram`

במתודה `start()` צרו את ארבעת האובייקטים הבאים:

| אובייקט | מזהה | שם | עוצמת אות |
| --- | ---: | --- | ---: |
| `ManualCart` | 101 | Manual cart | — |
| `WiredScanner` | 102 | Wired scanner | — |
| `WirelessRobot` | 103 | Wireless robot | 75 |
| `ControlStation` | — | — | 90 |

השתמשו בדיוק באותם אובייקטים בכל המערכים הבאים, בלי ליצור עותקים חדשים.

### משימה 1 – פולימורפיזם באמצעות מחלקת אב

צרו מערך מסוג `Equipment[]` המכיל את כל האובייקטים שניתן להכניס אליו.

עברו עליו בלולאה אחת וקראו ל-`status()` ול-`work()` של כל איבר.

### משימה 2 – פולימורפיזם באמצעות ממשק

צרו מערך מסוג `Connectable[]` המכיל את כל האובייקטים שיכולים להתחבר לרשת.

עברו על המערך בלולאה וקראו עבור כל איבר ל-`connect("WarehouseNet")` ולאחר מכן ל-`status()`.

החיבור חייב להתבצע ללא בדיקת סוג האובייקט, ללא המרה וללא תנאי נפרד לכל מחלקה.

### משימה 3 – בדיקת יכולות

עברו שוב על מערך ה-`Connectable[]`. עבור איברים המממשים גם את `Monitorable`:

- השתמשו ב-`instanceof`.
- בצעו המרה מתאימה.
- הדפיסו את עוצמת האות.

### משימה 4 – חישוב ממוצע

צרו מערך מסוג `Monitorable[]` ובו כל האובייקטים המתאימים.

כתבו מתודה המקבלת מערך כזה ומחזירה את ממוצע עוצמות האות מסוג `double`. אפשר להניח שהמערך אינו ריק.

```java
public double averageSignal(Monitorable[] items)
```

בדקו שהמתודה מחזירה 82.5 עבור האובייקטים שנוצרו.

---

## חלק ד׳ – שאלות הכנה לבחינה

ענו ללא הרצת הקוד, לאחר שמימשתם את המערכת.

### שאלה 1 – טיפוס המשתנה לעומת טיפוס האובייקט

נתונות ההכרזות הבאות:

```java
WirelessRobot robot = new WirelessRobot(103, "Wireless robot", 75);
Equipment e = robot;
Connectable c = robot;
WirelessConnectable w = robot;
Monitorable m = robot;
```

קבעו עבור כל שורה בנפרד האם היא מתקמפלת. אם כן, ציינו איזו מתודה נקראת ומה יהיה הפלט (או הערך המוחזר).

```java
e.work();
e.status();
c.status();
m.status();
c.connect("WarehouseNet");
w.connectWireless("WarehouseNet");
m.getSignalStrength();
c.work();
e.connect("WarehouseNet");
c.connectWireless("WarehouseNet");
((WirelessConnectable) c).connectWireless("WarehouseNet");
((Monitorable) e).getSignalStrength();
```

### שאלה 2 – המרות

נתון הקוד:

```java
Connectable c = new WiredScanner(102, "Wired scanner");
Monitorable m = (Monitorable) c;
System.out.println(m.getSignalStrength());
```

- האם הקוד מתקמפל?
- מה יקרה בזמן הריצה?
- כיצד אפשר למנוע את הבעיה באמצעות `instanceof`?

### שאלה 3 – מימושי ברירת מחדל

- מה יהיה הפלט של הקריאה `robot.status()` כאשר robot הוא מסוג `WirelessRobot`? הסבירו מדוע.
- מה יהיה הפלט של הקריאה `new ControlStation(90).status()` לאחר שפתרתם את ההתנגשות במימושים?
- האם טיפוס המשתנה יכול לשנות את בחירת המימוש בזמן ריצה?
- האם אפשר לקרוא ל-`getStatusMessage()` ישירות מתוך `WiredScanner`? מדוע?
- האם ממשק יכול לרשת יותר מממשק אחד? האם מחלקה יכולה לרשת יותר ממחלקה אחת?
- האם מחלקה אבסטרקטית שמממשת ממשק חייבת לממש את כל המתודות האבסטרקטיות שלו?

### שאלה 4 – משתני מופע בממשקים

נתון הממשק:

```java
public interface Counter {
    int value = 0;
    int[] values = {0};
}
```

נניח ששתי מחלקות שונות מממשות את הממשק.

- האם אפשר לבצע `Counter.value++`?
- האם אפשר לבצע `Counter.values[0]++`?
- האם שינוי האיבר במערך ישפיע על כל האובייקטים שמשתמשים במערך הזה, או רק על האובייקט שביצע את השינוי?
- האם נכון לשמור בממשק מידע שצריך להיות נפרד לכל אובייקט? הסבירו.

---

## חלק ה׳ – הרחבת רשות: שילוב ממשקים וחריגות

חזרו לכאן לאחר פתרון תרגיל 2.

צרו חריגה מסוג `InvalidNetworkException` היורשת מ-`Exception`.

עדכנו את החוזה של `Connectable` ואת המתודות הרלוונטיות ב-`WirelessConnectable` ובמחלקות המממשות, כך שניסיון להתחבר לרשת שערכה `null`, ריקה או מכילה רק רווחים יזרוק את החריגה במקום להדפיס הודעת הצלחה.

- גם קריאה ישירה ל-`connectWireless()` עם קלט לא תקין צריכה לזרוק את החריגה.
- אין לתפוס את החריגה במחלקות הציוד או בממשקים.
- עדכנו את הלולאה במשימה 2 כך שתטפל בחריגה עבור כל איבר בנפרד, תדפיס את הודעת השגיאה ותמשיך לאיבר הבא.
- באמצעות `finally`, הדפיסו `Connection attempt finished` לאחר כל ניסיון חיבור.
- בדקו את הלולאה פעם עם שם רשת תקין ופעם עם מחרוזת ריקה.

**שאלת חשיבה:** מדוע צריך לשנות את חתימות המתודות בממשק במקרה של Checked Exception? האם הדבר היה נדרש אילו החריגה ירשה מ-`RuntimeException`?

---

# תרגיל 2 – חריגות (Exceptions)

## מערכת להשאלת משחקים – Game Library

**משך מומלץ:** 45–60 דקות.

בתרגיל זה תממשו מערכת שבה משתמש יכול לשאול משחקים, להחזיר אותם ולצפות במלאי הקיים. המערכת צריכה להתמודד עם קלט שגוי ופעולות לא חוקיות באמצעות חריגות, מבלי שהתוכנית תקרוס.

התרגיל משלב מחלקות, מערך אובייקטים, לולאות, מחרוזות, פונקציות וטיפול בחריגות.

---

## חלק א׳ – המחלקה `Game`

צרו מחלקה המייצגת משחק בספרייה.

| משתנה מופע | טיפוס | תיאור |
| --- | --- | --- |
| `id` | `int` | מזהה ייחודי של המשחק |
| `name` | `String` | שם המשחק |
| `totalCopies` | `int` | מספר העותקים הכולל |
| `availableCopies` | `int` | מספר העותקים הזמינים כרגע |

### דרישות

- כל משתני המופע יהיו פרטיים.
- כתבו בנאי המקבל מזהה, שם ומספר עותקים כולל. בתחילת התוכנית כל העותקים זמינים. הניחו שהנתונים שמועברים לבנאי תקינים.
- הוסיפו את ה-getters הנחוצים.
- ממשו את `toString()` כך שתחזיר מחרוזת בפורמט הבא:

```text
101 | Minecraft | Available: 3/3
```

### פעולות

ממשו את המתודות:

```java
public void borrow(int amount) throws GameStockException
public void returnCopies(int amount) throws GameStockException
```

- בהשאלה, הפחיתו את כמות העותקים הזמינים בהתאם לכמות המבוקשת.
- בהחזרה, הגדילו את כמות העותקים הזמינים בהתאם לכמות המבוקשת.
- אם הכמות קטנה מ-1, זרקו `InvalidAmountException`.
- אם אין מספיק עותקים זמינים להשאלה, זרקו `GameStockException`.
- אם החזרה תגרום לכך שכמות העותקים הזמינים תהיה גדולה מכמות העותקים הכוללת, זרקו `GameStockException`.

**שימו לב:** אם פעולה נכשלת, מצב המשחק חייב להישאר בדיוק כפי שהיה לפניה.

---

## חלק ב׳ – יצירת חריגות משלכם

צרו שלוש מחלקות חריגה, כל אחת בקובץ נפרד.

| שם החריגה | מחלקת האב | מתי נזרקת? |
| --- | --- | --- |
| `InvalidAmountException` | `RuntimeException` | כמות העותקים אינה חיובית |
| `GameNotFoundException` | `RuntimeException` | לא קיים משחק עם המזהה המבוקש |
| `GameStockException` | `Exception` | השאלה או החזרה אינן אפשריות בגלל מצב המלאי |

לכל מחלקה יהיה בנאי המקבל הודעת שגיאה מסוג `String` ומעביר אותה לבנאי של מחלקת האב.

השתמשו בהודעות שגיאה משמעותיות. לדוגמה:

```text
Amount must be positive.
Game 999 was not found.
Not enough available copies.
Cannot return more copies than were borrowed.
```

חשבו: אילו מהחריגות מחייבות את המתודה הקוראת לטפל בהן או להצהיר עליהן? מדוע?

---

## חלק ג׳ – המחלקה `GameLibrary`

המחלקה תנהל מערך של אובייקטים מסוג `Game`.

אתחלו את המערך בבנאי עם המשחקים הבאים:

| ID | Name | Total copies |
| ---: | --- | ---: |
| 101 | Minecraft | 3 |
| 102 | Rocket League | 2 |
| 103 | Stardew Valley | 1 |
| 104 | Terraria | 4 |

ממשו את המתודות הבאות:

```java
public Game findGame(int id)
public void borrowGame(int id, int amount) throws GameStockException
public void returnGame(int id, int amount) throws GameStockException
public void printGames()
```

### דרישות

1. `findGame` מחפשת משחק במערך לפי המזהה שלו (לא לפי האינדקס במערך). אם המשחק אינו קיים, המתודה זורקת `GameNotFoundException`.
2. `borrowGame` מאתרת את המשחק וקוראת למתודת `borrow` שלו.
3. `returnGame` מאתרת את המשחק וקוראת למתודת `returnCopies` שלו.
4. `printGames` מדפיסה את כל המשחקים ואת מצב המלאי שלהם.

אין לתפוס את החריגות במחלקה זו. יש לאפשר להן לעבור אל המתודה שקראה לה.

---

## חלק ד׳ – המחלקה `GameLibraryProgram`

כתבו מתודת `start()` שיוצרת אובייקט מסוג `GameLibrary` ומנהלת את האינטראקציה עם המשתמש באמצעות `Scanner`.

הציגו תפריט בלולאה:

```text
1. Show all games
2. Borrow a game
3. Return a game
0. Exit
```

- בחירה ב-1 תציג את כל המשחקים.
- בחירה ב-2 או ב-3 תבקש מהמשתמש מזהה משחק ולאחר מכן את כמות העותקים.
- בחירה ב-0 תסיים את התוכנית.
- מספר אחר בתפריט יגרום להצגת הודעה מתאימה וחזרה לתפריט.

### טיפול בחריגות

קראו את הקלט באמצעות `scanner.nextLine()` והמירו את המחרוזות למספרים באמצעות `Integer.valueOf()` או `Integer.parseInt()`.

השתמשו ב-`try` ובמספר בלוקי `catch` כדי לטפל בחריגות:

- `NumberFormatException`
- `InvalidAmountException`
- `GameNotFoundException`
- `GameStockException`

בכל מקרה של חריגה, הדפיסו הודעת שגיאה מתאימה. עבור החריגות שיצרתם, השתמשו ב-`getMessage()`.

לאחר כל ניסיון להשאיל או להחזיר משחק (בין אם הצליח ובין אם נכשל, כולל קלט לא מספרי במהלך הפעולה), יש להדפיס באמצעות `finally`:

```text
Transaction finished.
```

לאחר שגיאה, התוכנית תמשיך להציג את התפריט ולקבל קלט חדש.

### דוגמת הרצה

```text
1. Show all games
2. Borrow a game
3. Return a game
0. Exit
> 2
Game ID: 101
Amount: 2
Game borrowed successfully.
Transaction finished.

> 2
Game ID: 101
Amount: 2
Error: Not enough available copies.
Transaction finished.

> 3
Game ID: 101
Amount: 1
Game returned successfully.
Transaction finished.

> 1
101 | Minecraft | Available: 2/3
102 | Rocket League | Available: 2/2
103 | Stardew Valley | Available: 1/1
104 | Terraria | Available: 4/4

> 0
Goodbye!
```

בדוגמה זו התפריט החוזר הושמט לקיצור.

---

## חלק ה׳ – בדיקות

הריצו כל אחד מהמקרים הבאים ובדקו שהתוכנית לא קורסת. עבור כל שורה בטבלה, התחילו מהמצב ההתחלתי של המערכת.

| פעולה | מזהה | כמות | מה צפוי? |
| --- | ---: | --- | --- |
| השאלה | 101 | 2 | הצלחה; נותר עותק אחד |
| השאלה | 102 | 3 | `GameStockException` |
| השאלה | 999 | 1 | `GameNotFoundException` |
| השאלה | 101 | 0 | `InvalidAmountException` |
| השאלה | 101 | -2 | `InvalidAmountException` |
| השאלה | 101 | abc | `NumberFormatException` |
| החזרה | 103 | 1 | `GameStockException` |

בדקו גם:

- השאלת כל העותקים של משחק ולאחר מכן ניסיון להשאיל עותק נוסף.
- השאלה ולאחר מכן החזרה של אותה כמות.
- הזנת טקסט במקום בחירה מספרית בתפריט.
- הזנת מזהה משחק שאינו מספר.
- לאחר פעולה שנכשלה, הציגו את המלאי ובדקו שלא השתנה.

---

## חלק ו׳ – שאלות הכנה לבחינה

פתרו את השאלות הבאות ללא הרצת הקוד.

### שאלה 1 – סדר ביצוע

מה יהיה הפלט בכל אחת משלוש הקריאות?

```java
public static void test(String input) {
    try {
        System.out.println("A");
        int number = Integer.valueOf(input);
        System.out.println("B");
        int result = 20 / number;
        System.out.println("C " + result);
    } catch (NumberFormatException e) {
        System.out.println("X");
    } catch (ArithmeticException e) {
        System.out.println("Y");
    } finally {
        System.out.println("Z");
    }
    System.out.println("END");
}
```

נתחו את הקריאות הבאות בנפרד:

```java
test("abc");
test("0");
test("5");
```

### שאלה 2 – מעבר חריגות בין מתודות

הניחו שמחלקת החריגה `GameStockException` ממומשת כפי שנדרש בתרגיל.

```java
public static void run() {
    try {
        System.out.println("A");
        checkStock();
        System.out.println("B");
    } catch (GameStockException e) {
        System.out.println("C");
    } finally {
        System.out.println("D");
    }
    System.out.println("E");
}

public static void checkStock() throws GameStockException {
    System.out.println("F");
    throw new GameStockException("No copies available");
}
```

- מה יהיה הפלט של הקריאה ל-`run()`?
- מה יקרה אם נסיר את `throws GameStockException` מהחתימה של `checkStock()` בלבד?
- מה יקרה אם נסיר רק את בלוק ה-`catch` ממתודת `run()`, מבלי לשנות את חתימתה?

### שאלה 3 – סדר בלוקי catch

האם הקוד הבא יתקמפל? הסבירו ותקנו במידת הצורך.

```java
try {
    int number = Integer.valueOf("abc");
} catch (Exception e) {
    System.out.println("Error");
} catch (NumberFormatException e) {
    System.out.println("Invalid number");
}
```

### שאלה 4 – שאלות פתוחות

1. מה ההבדל בין `throw` לבין `throws`?
2. מה ההבדל בין Checked Exception לבין Unchecked Exception?
3. מה יקרה כאשר נזרקת חריגה ואין בלוק `catch` מתאים במתודה הנוכחית?
4. האם `finally` מתבצע גם כאשר לא נזרקה חריגה?
5. מדוע בתרגיל אנחנו זורקים חריגות במחלקות הלוגיקה ותופסים אותן במחלקה שמנהלת את הקלט מהמשתמש?
6. האם ניתן להשתמש ב-`try` וב-`finally` ללא `catch`? מה יקרה אם תיזרק חריגה שאינה מטופלת?

---

## דגשים

- אין להשתמש ב-`catch (Exception e)` כתחליף לטיפול בחריגות הספציפיות.
- אין לתפוס חריגה באמצעות `catch` ריק.
- אין להשתמש ברשימות דינמיות, ב-Streams או ב-Lambda. השתמשו במערך רגיל.
- אין לבצע בדיקות מלאי או לעדכן את משתני המופע ישירות מתוך מחלקת התפריט.
- יש להקפיד על שמות משמעותיים, הזחות וחלוקת אחריות בין המחלקות.

**בהצלחה בבחינה!**
