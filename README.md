# مدیریت کارهای روزانه | To Do List

میان‌ترم عملی درس اصول طراحی نرم‌افزار، پیاده‌سازی ۱۲ داستان کاربری با جاوا و رابط خط فرمان.

[گزارش فارسی و نمودارها (PDF)](Report.pdf) · [طراحی دامنه](docs/domain) · [نمودارهای UML](docs/uml) · [تست‌ها](test)

## اجرا

به JDK 21 و ترمینال UTF-8 نیاز دارید. برنامه هیچ کتابخانهٔ جانبی یا پایگاه داده‌ای لازم ندارد.

### macOS و Linux

```sh
git clone https://github.com/pariagh84/Software_Design_Midterm.git
cd Software_Design_Midterm
mkdir -p out
javac -encoding UTF-8 -d out $(find src test -name '*.java')
java -cp out todo.Main
```

### Windows PowerShell

پس از دریافت پروژه از ریشهٔ مخزن اجرا کنید.

```powershell
New-Item -ItemType Directory -Force out
$sources = (Get-ChildItem src,test -Recurse -Filter *.java).FullName
javac -encoding UTF-8 -d out $sources
java -cp out todo.Main
```

## راهنمای استفاده

شمارهٔ گزینه‌ها را با ارقام انگلیسی وارد کنید. برای نمایش راهنما `?` و برای پایان برنامه `0` بزنید.
اطلاعات فقط تا پایان فرایند در حافظه می‌ماند. برای تعویض حساب گزینهٔ ۳ را بزنید و برنامه را باز نگه دارید.

|گزینه|کاربرد|
|---|---|
|۱ و ۲ و ۳|ثبت‌نام با رمز حداقل ۸ نویسه، ورود جداگانه و خروج از نشست|
|۴ و ۵ و ۶|ساخت فهرست با نام ۱ تا ۴۰ نویسه، نمایش شناسه و تعداد باز، حذف فهرست کاملاً خالی|
|۷|افزودن کار با عنوان ۱ تا ۸۰ نویسه، اولویت ۱ کم، ۲ متوسط یا ۳ زیاد و مهلت اختیاری|
|۸|نمایش مشخصات و شناسهٔ کارهای یک فهرست|
|۹|ویرایش کار باز، Enter برای حفظ مقدار، علامت `-` برای حذف تاریخ|
|۱۰|انتخاب ۱ برای انجام‌شده یا ۰ برای بازگشایی|
|۱۱|حذف کار پس از تأیید با `y` یا «بله». هر پاسخ دیگر انصراف است.|
|۱۲|نمایش کارهای باز با مهلت پیش از امروز، به ترتیب مهلت و سپس شناسه|

تاریخ میلادی را مانند `2099-12-31` با قالب `YYYY-MM-DD` وارد کنید. امروز بر اساس منطقهٔ زمانی رایانه تعیین می‌شود.
نام کاربری و نام فهرست پس از حذف فاصله‌های دو طرف با حساسیت به بزرگی حروف مقایسه می‌شوند. فاصله‌های رمز حفظ می‌شوند.
در ترمینال تعاملی جاوا رمز پنهان است. هنگام هدایت ورودی یا در محیط فاقد Console از ورودی عادی استفاده می‌شود.

## ساختار

|مسیر|مسئولیت|
|---|---|
|[Main](src/todo/Main.java)|ساخت مخزن‌ها و تزریق وابستگی‌ها، تعیین ساعت و شروع برنامه|
|[cli](src/todo/cli)|منو، ورودی، تأیید حذف و نمایش نتیجه از طریق Planner|
|[service](src/todo/service)|نشست، احراز هویت، کنترل مالکیت و هماهنگی کاربردها|
|[model](src/todo/model)|حساب، فهرست، کار، اولویت، جزئیات و هش رمز|
|[repository](src/todo/repository)|قراردادهای مستند خواندن و نوشتن|
|[memory](src/todo/memory)|پیاده‌سازی هر سه واسط با نگاشت درون‌حافظه‌ای|
|[error](src/todo/error)|تمایز خطای مخزن از نتیجهٔ خالی|
|[docs](docs)|فایل‌های اصلی Graphviz DOT و نمودار توالی SVG|

برای تبدیل فایل‌های DOT به SVG می‌توانید از Graphviz استفاده کنید. برای نمونه دستور زیر مدل دامنه را می‌سازد.

```sh
dot -Tsvg docs/domain/model.dot -o out/model.svg
```

## بررسی رفتار

پس از کامپایل در macOS یا Linux اجرا کنید.

```sh
java -cp out Acceptance
java -cp out RepositoryTest
java -cp out BoundaryTest
java -cp out todo.Main < test/session.txt
```

آزمون اول در هر دو نسخه ۷۲ بررسی موفق داشت. ساعت آزمایشی برای بررسی مهلت‌های گذشته جلو می‌رود.
آزمون دوم در نسخهٔ نهایی قرارداد مخزن و انتشار خطا را بررسی می‌کند. آزمون سوم یکتایی نام‌ها با فاصله‌های یونیکد، طول عنوان و رد ویرایش نامعتبر را می‌سنجد. فایل سناریو فقط دادهٔ ساختگی دارد.

برای مقایسهٔ مجدد دو نسخه در یک کلون تازه، از ریشهٔ پروژه اجرا کنید.

```sh
git worktree add --detach out/initial dc4b1e6
mkdir -p out/before
javac -encoding UTF-8 -d out/before $(find out/initial/src out/initial/test -name '*.java')
java -cp out/before Acceptance
java -cp out/before todo.Main < test/session.txt > out/before.txt
java -cp out todo.Main < test/session.txt > out/after.txt
cmp out/before.txt out/after.txt
git worktree remove out/initial
```

در اجرای مقایسه، خروجی دو نسخه بایت‌به‌بایت یکسان بود. جزئیات هر داستان در بخش مقایسهٔ رفتار دو نسخه در گزارش آمده است.

## مراحل ثبت‌شده

[طراحی دامنه](https://github.com/pariagh84/Software_Design_Midterm/pull/1) ·
[نسخهٔ اولیه](https://github.com/pariagh84/Software_Design_Midterm/pull/2) ·
[بازطراحی](https://github.com/pariagh84/Software_Design_Midterm/pull/3) ·
[نمودارها](https://github.com/pariagh84/Software_Design_Midterm/pull/4)
