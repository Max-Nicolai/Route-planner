# Transitor routing application

Transitor a

## Dependencies

commons-csv-1.8.jar
commons-logging-1.1.3.jar
dotenv-java-2.2.0.jar
gson-2.10.1.jar
jackson-annotations-2.17.1.jar
jackson-core-2.17.1.jar
jackson-databind-2.17.1.jar
jcommon-1.0.23.jar
jfreechart-1.5.3.jar
junit-platform-console-standalone-1.11.0-M2.jar
jxmapviewer2-2.5.jar
mysql-connector-j-8.4.0.jar

## How to run it

In order to launch the program go to [MainWindow.java](src\MainWindow.java) and run it.

## How to add .env file to store database credentials

- create file called ".env" in the root directory of the project
- use the template below and insert your credentials

DB_URL="jdbc:mysql://localhost:3306/DATABASE_NAME" 
DB_USER="root"
DB_PASSWORD="123"

## How to see the socio-econimic accessibility map 

Go to src\Mapper.java and run this file to see the accessibility map of Maastricht.

## How to set up the project if you are using IntelliJ

- go to the `lib` folder in the root directory of the project
- right click on `jxmapviewer.jar` file
- select "Add As Library"
- in the dialog window click Ok
- do the same steps with `gson-2.10.1.jar` library.

## How to add libraries if you are using VSCode and library imports don't work

- go to java project tab on the bottom left
- select reference libraries
- add files from `lib` folder to reference libraries by clicking on plus icon

## Folder Structure

The workspace contains two folders by default, where:

- `src`: the folder to maintain sources
- `lib`: the folder to maintain dependencies
- `resources`: the folder to maintain files used as data sources

> If you want to customize the folder structure, open `.vscode/settings.json` and update the related settings there.

## Dependency Management

The `JAVA PROJECTS` view allows you to manage your dependencies. More details can be found [here](https://github.com/microsoft/vscode-java-dependency#manage-dependencies).

#### Project contains information from Overpass API 0.7.61.5 4133829e, which is made available here under the Open Database License (ODbL).
.