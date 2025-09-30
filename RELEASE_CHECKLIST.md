# Release Checklist for Thought Canvas

## Pre-Release Steps

### 1. Code Quality
- [ ] All tests passing
- [ ] No lint warnings
- [ ] Code review completed
- [ ] API key security verified
- [ ] ProGuard rules tested

### 2. Build Configuration
- [ ] Version code incremented
- [ ] Version name updated
- [ ] Release build tested
- [ ] APK size optimized (<50MB)
- [ ] Signing configuration ready

### 3. App Store Preparation
- [ ] App icon (512x512 for Play Store)
- [ ] Feature graphics created
- [ ] Screenshots taken (phone + tablet)
- [ ] App description written
- [ ] Privacy policy created
- [ ] Terms of service ready

### 4. Testing
- [ ] Functional testing on multiple devices
- [ ] AI integration tested
- [ ] Offline functionality verified
- [ ] Background sync tested
- [ ] Performance testing completed

### 5. Documentation
- [ ] README updated
- [ ] CHANGELOG created
- [ ] API documentation current
- [ ] User guide available

## Build Commands

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease

# Bundle for Play Store
./gradlew bundleRelease
```

## Post-Release
- [ ] Monitor crash reports
- [ ] Track user feedback
- [ ] Plan next iteration
- [ ] Update documentation