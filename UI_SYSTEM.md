# Bible Pal - Native UI System

This document describes the elegant native UI system implemented for the Bible Pal Android app, featuring a sophisticated black and white theme with modern design principles.

## 🎨 Design Philosophy

The UI system is built around these core principles:

- **Elegance**: Clean, sophisticated design with subtle details
- **Minimalism**: Focus on content with reduced visual noise  
- **Accessibility**: High contrast and readable typography
- **Consistency**: Unified design language across all screens
- **Native Feel**: Follows Android Material Design 3 guidelines

## 🌓 Theme System

### Color Palette

The app uses a carefully crafted black and white color scheme:

#### Light Theme (White)
- **Background**: Pure white (#FFFFFF)
- **Surface**: Off-white (#FAFAFA) 
- **Primary**: Pure black (#000000)
- **Accent**: Gold (#FFD700) for highlights

#### Status Bar Solution
- **Status Bar**: Pure black (#000000) background
- **System Icons**: White (time, battery, signal strength, etc.)
- **Top Bars**: Extend into status bar area for seamless design
- **Navigation Bar**: White background with dark icons

### Status Bar Implementation

The app uses a **black status bar with white system icons** to ensure perfect visibility:

```kotlin
// MainActivity configuration
window.statusBarColor = BiblePalColors.Black.toArgb()
WindowCompat.getInsetsController(window, window.decorView).apply {
    isAppearanceLightStatusBars = false // White icons on black background
}
```

### Status Bar Aware Components

#### StatusBarAwareTopBar
```kotlin
StatusBarAwareTopBar(
    title = "Screen Title",
    navigationIcon = Icons.Default.ArrowBack,
    onNavigationClick = { /* handle back */ }
)
```

#### StatusBarAwareGreetingTopBar
```kotlin
StatusBarAwareGreetingTopBar(
    userName = "John Doe",
    onNotificationClick = { /* handle notifications */ },
    onProfileClick = { /* handle profile */ }
)
```

### Theme Features

- **Black status bar** with white system icons for perfect visibility
- **White app content** with black text and elements
- **Seamless top bar integration** extending into status bar area
- **Consistent navigation** with white bottom bar and dark icons
- **Proper contrast ratios** for accessibility

## 🧩 Component Library

### Status Bar Components

#### StatusBarSpacer
Adds proper spacing for status bar height:
```kotlin
StatusBarSpacer(backgroundColor = BiblePalColors.Black)
```

#### BlackTopBarScreen
Complete screen wrapper with black top bar:
```kotlin
BlackTopBarScreen(
    title = "Screen Title",
    navigationIcon = Icons.Default.ArrowBack,
    onNavigationClick = { /* handle back */ }
) { paddingValues ->
    // Screen content here
}
```

### Cards

#### ElegantCard
```kotlin
ElegantCard(
    onClick = { /* handle click */ },
    elevation = 2,
    borderWidth = 1
) {
    // Card content
}
```
- Subtle shadows and borders
- Smooth click animations
- Customizable elevation

#### MinimalCard
```kotlin
MinimalCard(
    onClick = { /* handle click */ }
) {
    // Card content
}
```
- Clean, borderless design
- Tonal elevation for depth
- Perfect for secondary content

#### GlassCard
```kotlin
GlassCard(
    onClick = { /* handle click */ }
) {
    // Card content
}
```
- Glass-like transparency effect
- Higher elevation for prominence
- Ideal for hero sections

### Buttons

#### PrimaryButton
```kotlin
PrimaryButton(
    text = "Continue",
    onClick = { /* handle click */ },
    icon = Icons.Default.ArrowForward,
    isLoading = false
)
```
- High contrast design
- Loading state support
- Optional icon integration

#### SecondaryButton
```kotlin
SecondaryButton(
    text = "Cancel",
    onClick = { /* handle click */ },
    icon = Icons.Default.Close
)
```
- Outlined style
- Consistent with primary button
- Perfect for secondary actions

#### FloatingActionButton
```kotlin
FloatingActionButton(
    onClick = { /* handle click */ },
    icon = Icons.Default.Add
)
```
- Rounded corners for modern feel
- Elevated design
- Smooth press animations

### Text Fields

#### ElegantTextField
```kotlin
ElegantTextField(
    value = text,
    onValueChange = { text = it },
    label = "Email",
    placeholder = "Enter your email",
    leadingIcon = Icons.Default.Email,
    isError = false,
    errorMessage = "Invalid email"
)
```
- Clean, rounded design
- Integrated error handling
- Icon support
- Proper focus states

#### SearchTextField
```kotlin
SearchTextField(
    value = searchQuery,
    onValueChange = { searchQuery = it },
    placeholder = "Search...",
    leadingIcon = Icons.Default.Search
)
```
- Pill-shaped design
- Optimized for search use cases
- Clear button integration

#### MultilineTextField
```kotlin
MultilineTextField(
    value = text,
    onValueChange = { text = it },
    label = "Description",
    minLines = 3,
    maxLines = 6
)
```
- Expandable text area
- Configurable line limits
- Consistent styling

### Navigation

#### ElegantTopBar
```kotlin
ElegantTopBar(
    title = "Screen Title",
    navigationIcon = Icons.Default.ArrowBack,
    onNavigationClick = { /* navigate back */ },
    actions = {
        IconButton(onClick = { /* action */ }) {
            Icon(Icons.Default.MoreVert, contentDescription = "More")
        }
    }
)
```
- Clean, minimal design
- Flexible action support
- Proper typography hierarchy

#### ElegantBottomNavigation
```kotlin
ElegantBottomNavigation(
    items = bottomNavItems,
    selectedRoute = currentRoute,
    onItemClick = { route -> /* navigate */ }
)
```
- Smooth animations
- Badge support
- Elegant selection indicators
- Customizable icons

## 📱 Screen Examples

### Enhanced Home Screen

The home screen showcases the UI system with:

- **Hero section** with gradient background
- **Quick action cards** for main features
- **Content sections** with horizontal scrolling
- **Smooth animations** and transitions
- **Loading states** with elegant indicators

### Settings Screen

Demonstrates advanced UI patterns:

- **Section headers** with proper typography
- **Toggle switches** for preferences
- **List items** with consistent spacing
- **Theme switching** functionality

### UI Showcase Screen

A comprehensive demo of all components:

- **All card types** with examples
- **Button variations** and states
- **Text field types** and validation
- **Typography scale** demonstration
- **Color palette** visualization

## 🎯 Usage Guidelines

### Do's
- ✅ Use consistent spacing (8dp grid system)
- ✅ Follow the established color palette
- ✅ Implement proper loading states
- ✅ Add smooth animations for interactions
- ✅ Ensure proper contrast ratios
- ✅ Use semantic color names

### Don'ts
- ❌ Mix different card styles unnecessarily
- ❌ Use colors outside the defined palette
- ❌ Ignore loading and error states
- ❌ Create jarring animations
- ❌ Compromise accessibility
- ❌ Inconsistent spacing

## 🔧 Implementation

### Adding New Components

1. Create component in `presentation/components/`
2. Follow existing naming conventions
3. Use Material 3 design tokens
4. Support both light and dark themes
5. Add to UI showcase for testing

### Theme Customization

1. Update colors in `ui/theme/Color.kt`
2. Modify theme definitions in `ui/theme/Theme.kt`
3. Test in both light and dark modes
4. Ensure accessibility compliance

### Component Testing

Use the UI Showcase screen (`UIShowcaseScreen`) to:
- Test all component variations
- Verify theme switching
- Check animations and interactions
- Validate accessibility

## 🚀 Performance

The UI system is optimized for:

- **Smooth 60fps animations**
- **Efficient recomposition**
- **Minimal overdraw**
- **Fast theme switching**
- **Lazy loading** for large lists

## 📚 Resources

- [Material Design 3](https://m3.material.io/)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Android Accessibility](https://developer.android.com/guide/topics/ui/accessibility)
- [Color Contrast Guidelines](https://www.w3.org/WAI/WCAG21/Understanding/contrast-minimum.html)

## 🔄 Future Enhancements

Planned improvements:

- **Custom font integration**
- **Advanced animations**
- **Haptic feedback**
- **Dynamic color extraction**
- **Accessibility improvements**
- **Component variants**

---

This UI system provides a solid foundation for building beautiful, accessible, and performant Android applications with a distinctive black and white aesthetic.
