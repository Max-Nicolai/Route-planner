## Application description

Transitor app allows to calculate the distance between any two postcode and time it would take to traverse this disatance.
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

Meanwhile, the compiled output files will be generated in the `bin` folder by default.

> If you want to customize the folder structure, open `.vscode/settings.json` and update the related settings there.

## Dependency Management

The `JAVA PROJECTS` view allows you to manage your dependencies. More details can be found [here](https://github.com/microsoft/vscode-java-dependency#manage-dependencies).
