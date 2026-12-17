# PackPerfect

## Project Overview
PackPerfect is a Android app I developed to help people organise their packing before travelling. Users can create trips, make packing lists and keep track of what they have packed and what they still need to pack.
## Main Features
- Create, view, edit and delete trips.
- Select departure and return dates using a date picker.
- Add, edit and delete packing items.
- Select item quantities and categories.
- Mark items as packed and track packing percentages.
- Capture and save item photos.
- Check unpacked items using WorkManager.
- Receive live lighting and phone tilt feedback.
- Support portrait, landscape, light and dark modes.
## Technologies Used
Kotlin
Jetpack Compose
Material 3
Room database
ViewModel and StateFlow
Navigation Compose
CameraX
WorkManager
Android sensors

JUnit and Compose UI testing
## Application Screens
1. Home / My Trips
2. Add Trip
3. Trip Details
4. Edit Trip
5. Packing List
6. Add Packing Item
7. Edit Packing Item
## Installation and Setup
Clon the repository:
git clone https://github.com/s00265100/PackPerfect.git
## Testing
I carried out both unit testing and UI testing.
The unit tests check the packing percentage when the list is empty, nothing is packed, half is packed and everything is packed.
The UI tests check the application context, home screen, navigation and form validation.
All 8 automated tests passed.
I also manually tested the camera, sensors, database persistence, WorkManager, screen rotation and darrk mode.
Test	Result
Empty packing list-Passed
Half-packed list-Passed
Fully packed list-Passed
Unpacked list-Passed
Application context-Passed
Home screen display-Passsed
Add Trip navigation-Passed
Empty trip form validation-Passed
Total automated tests: 8 passed.
## Known Limitations
-All data is stored locally
-Sensor functionality depends on the device
-The accelerometer only checks sideways tilt
-There is no login or registration
## Prototype Link

## Author
- Name: Mansura Khajra
- Student ID: S00265100
- Course: Software Development
- College: Atlantic Technological University, Sligo
- Module: Mobile Applications Development