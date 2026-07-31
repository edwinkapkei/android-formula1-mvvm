As a big fan of Formula1 I decided to build an app with basic information about the sport while utilising the clean architecture principles recommended by Google. 

This is an unofficial, fan-made project and is not affiliated with, endorsed by, or sponsored by Formula 1, Formula One Licensing BV, Formula One World Championship Limited, or any F1 team. "Formula 1", "F1", and related marks are trademarks of their respective owners.

The purpose of this project is to help me get a deeper understanding to to approaches of clean architecture. The app is written in Kotlin.

This app uses the Jolpica Motor Racing API (https://github.com/jolpica/jolpica-f1) for information on races, drivers and teams. A big thank you to Jolpica developers for providing the data.

The app also borrows from the BoxBox Formula1 app (https://github.com/BrightDV/BoxBox) so a big thank you to the developers.

Currently the app has three screens:
- Race schedule
- Drivers on the grid
- Teams/Constructors

The project is under development and I will be adding new features and making improvements to the UI

Changes 
- Migrated from Views to Compose
- Switched from Hilt to Koin, Retrofit to Ktor
