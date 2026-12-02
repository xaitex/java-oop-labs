chcp 65001
rem Практична робота №12: шлях до db.properties передається через аргументи командного рядка
java -Dfile.encoding=UTF-8 -cp "target/classes;%USERPROFILE%\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar" ua.edu.sumdu.j2se.pr4.BookDriver db.properties
pause
