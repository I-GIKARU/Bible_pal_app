# Bible Pal - Android Compose App

This is the Android Compose version of the Bible Pal app, migrated from Flutter.

## Architecture

The app follows modern Android development practices with:

- **Jetpack Compose** for UI
- **MVVM Architecture** with ViewModels
- **Repository Pattern** for data management
- **Koin** for dependency injection
- **Retrofit** for networking
- **DataStore** for local preferences
- **Navigation Compose** for navigation
- **Coil** for image loading

## Project Structure

```
app/src/main/java/com/example/bible_pal_app/
├── data/
│   ├── api/           # API service interfaces
│   ├── local/         # Local storage (DataStore)
│   ├── model/         # Data models
│   └── repository/    # Repository implementations
├── di/                # Dependency injection modules
├── navigation/        # Navigation setup
├── presentation/      # UI layer
│   ├── auth/          # Authentication screens
│   ├── home/          # Home screen
│   └── components/    # Reusable UI components
└── ui/theme/          # App theming
```

## Features Implemented

### ✅ Completed
- **Authentication System**
  - Login screen with email/password
  - Registration screen with user details
  - JWT token management
  - Secure local storage

- **Home Screen**
  - Welcome section
  - Quick action cards
  - Featured content display
  - Recent prayers
  - Featured products

- **Data Models**
  - User, Prayer, Content, Group
  - Donation, Charity, Product
  - API response wrappers

- **Networking Layer**
  - Complete API service interface
  - Repository pattern implementation
  - Error handling

- **UI Components**
  - ContentCard, ProductCard, PrayerCard
  - QuickActionCard
  - Consistent theming

### 🚧 To Be Implemented
- Content detail screens
- Prayer management screens
- Community/Groups functionality
- Shop and product details
- Profile management
- Donation system
- Push notifications
- Offline support

## Setup Instructions

1. **Prerequisites**
   - Android Studio Hedgehog or later
   - Kotlin 1.9+
   - Android SDK 24+

2. **Backend Setup**
   - Ensure your FastAPI server is running
   - Update the base URL in `NetworkModule.kt` if needed
   - Default: `http://10.0.2.2:8000/api/` (Android emulator localhost)

3. **Build and Run**
   ```bash
   ./gradlew assembleDebug
   ./gradlew installDebug
   ```

## Migration from Flutter

### Key Differences

| Flutter | Android Compose |
|---------|----------------|
| Riverpod | Koin + ViewModels |
| Dio | Retrofit + OkHttp |
| SharedPreferences | DataStore |
| GoRouter | Navigation Compose |
| CachedNetworkImage | Coil |
| flutter_secure_storage | EncryptedSharedPreferences |

### Data Models
All Flutter models have been converted to Kotlin data classes with:
- Kotlinx Serialization for JSON parsing
- Proper null safety
- Extension functions for computed properties

### State Management
- Flutter's Riverpod → Android ViewModels with StateFlow
- Reactive UI updates using `collectAsStateWithLifecycle()`
- Proper lifecycle awareness

### Navigation
- Flutter's GoRouter → Navigation Compose
- Type-safe navigation with sealed classes
- Deep linking support ready

## API Integration

The app expects the same API endpoints as the Flutter version:

- `POST /auth/login` - User login
- `POST /auth/register` - User registration
- `GET /auth/me` - Get current user
- `GET /content` - Get content list
- `GET /prayers` - Get prayers
- `GET /products` - Get products
- And more...

## Theming

The app uses Material 3 theming with:
- Primary color: Deep Green (#2E7D32)
- Secondary color: Warm Orange (#FFB74D)
- Support for light/dark themes
- Dynamic color support (Android 12+)

## Testing

Run tests with:
```bash
./gradlew test
./gradlew connectedAndroidTest
```

## Contributing

1. Follow the existing architecture patterns
2. Add new screens in the `presentation` package
3. Create corresponding ViewModels for state management
4. Update navigation in `BiblePalNavigation.kt`
5. Add repository methods for new API endpoints

## Performance Considerations

- Lazy loading for lists
- Image caching with Coil
- Proper state management to avoid recomposition
- Efficient navigation with proper back stack management

## Security

- JWT tokens stored securely in DataStore
- Network security with certificate pinning (can be added)
- Input validation on all forms
- Secure API communication over HTTPS

## Next Steps

1. Implement remaining screens (Prayers, Community, Shop, Profile)
2. Add offline support with Room database
3. Implement push notifications
4. Add comprehensive testing
5. Performance optimization
6. Accessibility improvements
7. CI/CD pipeline setup
# Bible_pal_app
# Bible_pal_app
