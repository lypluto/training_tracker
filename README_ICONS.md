# Category and exercise icons

Icons are referenced by resource ID in `IconRes.kt`. You can use either:

- **Vector drawables** (current): XML files in `res/drawable/`, e.g. `ic_category_chest.xml`.
- **Raster images**: PNG or WebP in `res/drawable/` with the **same file name** (no extension in code), e.g. `ic_category_chest.png`.

## Replacing with your own images

1. Add your image files to `app/src/main/res/drawable/`.
2. Use these exact names so no code change is needed:

**Categories:**  
`ic_category_chest`, `ic_category_back`, `ic_category_shoulders`, `ic_category_arms`,  
`ic_category_lowerbody`, `ic_category_abs`, `ic_category_others`, `ic_category_cardio`

**Exercises / measurement:**  
`ic_exercise_weight`, `ic_exercise_time`, `ic_exercise_count`,  
`ic_exercise_bench`, `ic_exercise_pullup`, `ic_exercise_curl`, `ic_exercise_squat`,  
`ic_exercise_deadlift`, `ic_exercise_treadmill`, `ic_exercise_run`, `ic_exercise_row`, `ic_exercise_abs`

3. If you add new icon files with different names, update `IconRes.kt` to return the new drawable IDs.

Recommended size: **48dp equivalent** (e.g. 48×48 px for mdpi, or 144×144 for xxhdpi). Single-color or tintable assets work best with the app’s `ColorFilter.tint()`.
