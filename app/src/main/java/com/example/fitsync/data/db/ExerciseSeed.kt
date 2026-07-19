package com.example.fitsync.data.db

import com.example.fitsync.data.db.entry.WorkoutListEntry

/**
 * წინასწარ ჩაშენებული (pre-installed) ვარჯიშების კატალოგი, რომელიც აპლიკაციის
 * გაშვებაზე ავტომატურად სინქრონდება ბაზაში [CatalogSeeder]-ის მეშვეობით.
 *
 * ვარჯიშები დაჯგუფებულია **პარტიებად (batch)** [CURRENT_VERSION]-ის მიხედვით.
 * მომხმარებელს ინახავს ბოლოს დამატებული პარტიის ვერსია; ყოველ განახლებაზე ემატება
 * მხოლოდ უფრო ახალი პარტიები — ასე არსებული (მათ შორის მომხმარებლის მიერ შეყვანილი)
 * მონაცემები არასდროს იშლება და დუბლიკატები არ იქმნება.
 *
 * ფოტოები ინახება `app/src/main/assets/exercises/<muscleGroup>/` საქაღალდეებში
 * და იტვირთება `file:///android_asset/...` URI-ით (Coil-ს asset-ების და gif-ის
 * მხარდაჭერა უკვე აქვს [com.example.fitsync.WorkoutApplication]-ში).
 *
 * ახალი პარტიის დასამატებლად:
 *  1. ჩააგდე ფოტოები ახალ `assets/exercises/<group>/` საქაღალდეში.
 *  2. დაამატე ჩანაწერების ახალი სია (`muscleGroup` = `Strings.muscleGroupEn`-ის კანონიკური სახელი;
 *     ახალი ჯგუფი ჯერ `Strings`-შიც უნდა დაემატოს).
 *  3. გაზარდე [CURRENT_VERSION] და დაარეგისტრირე სია [batches]-ში ახალი ვერსიის ქვეშ.
 */
object ExerciseSeed {

    /**
     * seed-ის მიმდინარე ვერსია. ყოველ ჯერზე, როცა ახალ პარტიას ამატებ [batches]-ში,
     * გაზარდე ეს რიცხვი — მხოლოდ ასე ჩაეწერება ის არსებულ მომხმარებლებს განახლებისას.
     */
    const val CURRENT_VERSION = 2

    private const val ASSET_BASE = "file:///android_asset/exercises"

    /** კისრის ვარჯიშები (წყარო: fitnessprogramer.com/exercise-primary-muscle/neck) */
    private val neck: List<WorkoutListEntry> = listOf(
        neckExercise("Weighted Lateral Neck Flexion", "weighted-lateral-neck-flexion.gif"),
        neckExercise("Weighted Lying Neck Extension (Neck Harness)", "weighted-lying-neck-extension-harness.gif"),
        neckExercise("Weighted Lying Neck Flexion (Neck Harness)", "weighted-lying-neck-flexion-harness.gif"),
        neckExercise("Gittleson Shrug", "gittleson-shrug.gif"),
        neckExercise("Diagonal Neck Stretch", "diagonal-neck-stretch.png"),
        neckExercise("Neck Rotation Stretch", "neck-rotation-stretch.gif"),
        neckExercise("Neck Flexion Stretch", "neck-flexion-stretch.png"),
        neckExercise("Neck Extension Stretch", "neck-extension-stretch.png"),
        neckExercise("Side Neck Stretch", "side-neck-stretch.gif"),
        neckExercise("Side Push Neck Stretch", "side-push-neck-stretch.gif"),
        neckExercise("Front and Back Neck Stretch", "front-and-back-neck-stretch.gif"),
        neckExercise("Chin Tuck", "chin-tuck.gif"),
        neckExercise("Prone Cervical Extension", "prone-cervical-extension.gif"),
        neckExercise("Kneeling Neck Stretch", "kneeling-neck-stretch.gif"),
        neckExercise("Weighted Neck Harness Extension", "weighted-neck-harness-extension.gif"),
        neckExercise("Lying Weighted Neck Flexion", "lying-weighted-neck-flexion.gif"),
        neckExercise("Lying Weighted Neck Extension", "lying-weighted-neck-extension.gif"),
        neckExercise("Lever Neck Right Side Flexion (plate loaded)", "lever-neck-right-side-flexion.gif"),
        neckExercise("Lever Neck Extension (plate loaded)", "lever-neck-extension.gif"),
        neckExercise("Cable Seated Neck Flexion with head harness", "cable-seated-neck-flexion.gif"),
        neckExercise("Cable Seated Neck Extension with head harness", "cable-seated-neck-extension.gif"),
        neckExercise("Sphinx Stretch", "sphinx-stretch.gif"),
        neckExercise("Floor Hyperextension", "floor-hyperextension.gif"),
        neckExercise("Bhujangasana (Cobra Abdominal Stretch)", "cobra-abdominal-stretch.gif"),
        neckExercise("Fish Pose", "fish-pose.gif"),
        neckExercise("Superman", "superman.gif"),
    )

    /** ტრაპეციის ვარჯიშები (წყარო: fitnessprogramer.com/exercise-primary-muscle/trapezius) */
    private val trapezius: List<WorkoutListEntry> = listOf(
        trapeziusExercise("Overhead Shrug", "overhead-shrug.gif"),
        trapeziusExercise("Gittleson Shrug", "gittleson-shrug.gif"),
        trapeziusExercise("45 Degree Incline Dumbbell Row", "45-degree-incline-dumbbell-row.gif"),
        trapeziusExercise("Dumbbell Shrug", "dumbbell-shrug.gif"),
        trapeziusExercise("Cable Shrug", "cable-shrug.gif"),
        trapeziusExercise("Barbell Shrug", "barbell-shrug.gif"),
        trapeziusExercise("Behind The Back Barbell Shrug", "behind-the-back-barbell-shrug.gif"),
        trapeziusExercise("Dumbbell Incline Shrug", "dumbbell-incline-shrug.gif"),
        trapeziusExercise("Prone Incline Shrug", "prone-incline-shrug.gif"),
        trapeziusExercise("Lever Shrug", "lever-shrug.gif"),
        trapeziusExercise("Rear Delt Fly Machine", "rear-delt-fly-machine.gif"),
        trapeziusExercise("Lever Gripless Shrug", "lever-gripless-shrug.gif"),
        trapeziusExercise("Cable Rear Delt Fly", "cable-rear-delt-fly.gif"),
        trapeziusExercise("Bent Over Lateral Raise", "bent-over-lateral-raise.gif"),
        trapeziusExercise("Cable Upright Row", "cable-upright-row.gif"),
        trapeziusExercise("Face Pull", "face-pull.gif"),
        trapeziusExercise("Half Kneeling High Cable Row Rope", "half-kneeling-high-cable-row-rope.gif"),
        trapeziusExercise("Dumbbell Raise", "dumbbell-raise.gif"),
        trapeziusExercise("Dumbbell Upright Row", "dumbbell-upright-row.gif"),
        trapeziusExercise("Bodyweight Military Press", "bodyweight-military-press.gif"),
        trapeziusExercise("Kneeling High Pulley Row", "kneeling-high-pulley-row.gif"),
        trapeziusExercise("Ez Bar Upright Row", "ez-bar-upright-row.gif"),
        trapeziusExercise("Band Pull-Apart", "band-pull-apart.gif"),
        trapeziusExercise("Bent Over Reverse Cable Fly", "bent-over-reverse-cable-fly.gif"),
        trapeziusExercise("Bent-Over Barbell Reverse Raise", "bent-over-barbell-reverse-raise.gif"),
        trapeziusExercise("Barbell Rear Delt Raise", "barbell-rear-delt-raise.gif"),
        trapeziusExercise("Smith Machine Shrug", "smith-machine-shrug.gif"),
        trapeziusExercise("Incline Dumbbell Reverse Fly", "incline-dumbbell-reverse-fly.gif"),
        trapeziusExercise("Incline Dumbbell Y-Raise", "incline-dumbbell-y-raise.gif"),
        trapeziusExercise("Dumbbell Incline T-Raise", "dumbbell-incline-t-raise.gif"),
        trapeziusExercise("Swimming", "swimming.gif"),
        trapeziusExercise("Bent Over Rear Delt Fly (Gymstick)", "bent-over-rear-delt-fly-gymstick.gif"),
        trapeziusExercise("Scapular Protraction and Retraction", "scapular-protraction-and-retraction.gif"),
        trapeziusExercise("Cross Cable Face Pull", "cross-cable-face-pull.gif"),
        trapeziusExercise("Elbow Reverse Push-Up", "elbow-reverse-push-up.gif"),
        trapeziusExercise("Scapula Dips", "scapula-dips.gif"),
        trapeziusExercise("Push-Up Plus", "push-up-plus.gif"),
        trapeziusExercise("Seated Ballerina Exercise", "seated-ballerina.gif"),
        trapeziusExercise("Seated Scapular Retraction Exercise", "seated-scapular-retraction.gif"),
        trapeziusExercise("Foam Roller Rhomboids", "foam-roller-rhomboids.gif"),
        trapeziusExercise("Foam Roller Upper Back", "foam-roller-upper-back.gif"),
        trapeziusExercise("Scapula Pull-up", "scapula-pull-up.gif"),
        trapeziusExercise("Serratus Wall Slide With Foam Roller", "serratus-wall-slide-foam-roller.gif"),
        trapeziusExercise("Dip Shrugs (Serratus Shrugs)", "dip-shrugs.gif"),
        trapeziusExercise("Wide Grip Barbell Bent Over Row Plus", "wide-grip-barbell-bent-over-row-plus.gif"),
        trapeziusExercise("Wide Grip Alternate Barbell Bent Over Row Plus", "wide-grip-alternate-barbell-bent-over-row-plus.gif"),
        trapeziusExercise("One-Arm Dumbbell Upright Row", "one-arm-dumbbell-upright-row.gif"),
        trapeziusExercise("Cable Y Raise", "cable-y-raise.gif"),
        trapeziusExercise("Barbell Upright Row", "barbell-upright-row.gif"),
        trapeziusExercise("Resistance Band Bent Over Rear Delt Fly", "resistance-band-bent-over-rear-delt-fly.gif"),
        trapeziusExercise("Resistance Band Pull Apart", "resistance-band-pull-apart.gif"),
        trapeziusExercise("Single Arm Upright Row (Gymstick)", "single-arm-upright-row-gymstick.gif"),
        trapeziusExercise("Face Pull With Resistance Band", "face-pull-with-resistance-band.gif"),
    )

    /**
     * seed-ის ვერსია → იმ პარტიაში შემავალი ვარჯიშები.
     * გასაღები არის ის [CURRENT_VERSION], რომელზეც ეს პარტია პირველად დაემატა.
     */
    private val batches: Map<Int, List<WorkoutListEntry>> = mapOf(
        1 to neck,
        2 to trapezius,
    )

    /** ყველა წინასწარ ჩაშენებული ვარჯიში (ყველა პარტია ერთად). */
    val all: List<WorkoutListEntry> get() = batches.values.flatten()

    /**
     * ვარჯიშები, რომლებიც [installedVersion]-ის შემდეგ დაემატა.
     * fresh install-ზე `installedVersion = 0` → ბრუნდება ყველა პარტია.
     */
    fun exercisesAddedAfter(installedVersion: Int): List<WorkoutListEntry> =
        batches.filterKeys { it > installedVersion }.values.flatten()

    private fun neckExercise(name: String, imageFile: String) = WorkoutListEntry(
        name = name,
        muscleGroup = "Neck",
        imageUri = "$ASSET_BASE/neck/$imageFile"
    )

    private fun trapeziusExercise(name: String, imageFile: String) = WorkoutListEntry(
        name = name,
        muscleGroup = "Trapezius",
        imageUri = "$ASSET_BASE/trapezius/$imageFile"
    )
}
