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
    const val CURRENT_VERSION = 3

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

    /** მკერდის ვარჯიშები (წყარო: fitnessprogramer.com/exercise-primary-muscle/chest) */
    private val chest: List<WorkoutListEntry> = listOf(
        chestExercise("Bench Press", "bench-press.gif"),
        chestExercise("Arm Scissors", "arm-scissors.gif"),
        chestExercise("Incline Chest Fly Machine", "incline-chest-fly-machine.gif"),
        chestExercise("Pec Deck Fly", "pec-deck-fly.gif"),
        chestExercise("Dumbbell Pullover", "dumbbell-pullover.gif"),
        chestExercise("Low Cable Crossover", "low-cable-crossover.gif"),
        chestExercise("High Cable Crossover", "high-cable-crossover.gif"),
        chestExercise("Cable Upper Chest Crossovers", "cable-upper-chest-crossovers.gif"),
        chestExercise("Incline Barbell Bench Press", "incline-barbell-bench-press.gif"),
        chestExercise("Dumbbell Fly", "dumbbell-fly.gif"),
        chestExercise("Dumbbell Bench Press", "dumbbell-bench-press.gif"),
        chestExercise("Cable Crossover", "cable-crossover.gif"),
        chestExercise("One-Arm Cable Chest Press", "one-arm-cable-chest-press.gif"),
        chestExercise("Single-Arm Cable Crossover", "single-arm-cable-crossover.gif"),
        chestExercise("Incline Dumbbell Fly", "incline-dumbbell-fly.gif"),
        chestExercise("Incline Dumbbell Press", "incline-dumbbell-press.gif"),
        chestExercise("Reverse Grip Incline Dumbbell Press", "reverse-grip-incline-dumbbell-press.gif"),
        chestExercise("Machine Fly", "machine-fly.gif"),
        chestExercise("Decline Dumbbell Press", "decline-dumbbell-press.gif"),
        chestExercise("Lever Incline Chest Press", "lever-incline-chest-press.gif"),
        chestExercise("Chest Dips", "chest-dips.gif"),
        chestExercise("Assisted Chest Dip", "assisted-chest-dip.gif"),
        chestExercise("Lying Cable Fly", "lying-cable-fly.gif"),
        chestExercise("Drop Push-Up", "drop-push-up.gif"),
        chestExercise("Inner Chest Press Machine", "inner-chest-press-machine.gif"),
        chestExercise("Decline Dumbbell Fly", "decline-dumbbell-fly.gif"),
        chestExercise("Incline Dumbbell Hammer Press", "incline-dumbbell-hammer-press.gif"),
        chestExercise("Dumbbell Upward Fly", "dumbbell-upward-fly.gif"),
        chestExercise("Narrow Grip Wall Push-Up", "narrow-grip-wall-push-up.gif"),
        chestExercise("Shoulder Stretch Behind The Back", "shoulder-stretch-behind-the-back.gif"),
        chestExercise("Barbell Pullover", "barbell-pullover.gif"),
        chestExercise("Lying Cable Pullover", "lying-cable-pullover.gif"),
        chestExercise("Decline Chest Press Machine", "decline-chest-press-machine.gif"),
        chestExercise("Lying Chest Press Machine", "lying-chest-press-machine.gif"),
        chestExercise("Wall Push-up", "wall-push-up.gif"),
        chestExercise("Smith Machine Hex Press", "smith-machine-hex-press.gif"),
        chestExercise("Close-grip Incline Dumbbell Press", "close-grip-incline-dumbbell-press.gif"),
        chestExercise("Kneeling Push-up", "kneeling-push-up.gif"),
        chestExercise("Decline Cable Fly", "decline-cable-fly.gif"),
        chestExercise("Smith Machine Bench Press", "smith-machine-bench-press.gif"),
        chestExercise("Smith Machine Incline Bench Press", "smith-machine-incline-bench-press.gif"),
        chestExercise("Parallel Bar Dips", "parallel-bar-dips.gif"),
        chestExercise("Back and Pec Stretch", "back-and-pec-stretch.gif"),
        chestExercise("Lever Incline Hammer Chest Press", "lever-incline-hammer-chest-press.gif"),
        chestExercise("Lever Crossovers", "lever-crossovers.gif"),
        chestExercise("Reverse Grip Dumbbell Bench Press", "reverse-grip-dumbbell-bench-press.gif"),
        chestExercise("Lever Chest Press", "lever-chest-press.gif"),
        chestExercise("Incline Push-up", "incline-push-up.gif"),
        chestExercise("Svend Press", "svend-press.gif"),
        chestExercise("Reverse Push-up", "reverse-push-up.gif"),
        chestExercise("Alternate Dumbbell Bench Press", "alternate-dumbbell-bench-press.gif"),
        chestExercise("Close-Grip Dumbbell Press", "close-grip-dumbbell-press.gif"),
        chestExercise("Clap Push-Up", "clap-push-up.gif"),
        chestExercise("Above Head Chest Stretch", "above-head-chest-stretch.gif"),
        chestExercise("Dynamic Chest Stretch", "dynamic-chest-stretch.gif"),
        chestExercise("Single Dumbbell Close-grip Press", "single-dumbbell-close-grip-press.gif"),
        chestExercise("Kneeling Diamond Push-Up", "kneeling-diamond-push-up.gif"),
        chestExercise("Dips Between Chairs", "dips-between-chairs.gif"),
        chestExercise("Push-up With Push-up Bars", "push-up-with-push-up-bars.gif"),
        chestExercise("Smith Machine Decline Bench Press", "smith-machine-decline-bench-press.gif"),
        chestExercise("One Arm Decline Cable Fly", "one-arm-decline-cable-fly.gif"),
        chestExercise("Korean Dips", "korean-dips.gif"),
        chestExercise("Straight Bar Dip", "straight-bar-dip.gif"),
        chestExercise("Dumbbell One Arm Reverse Grip Press", "dumbbell-one-arm-reverse-grip-press.gif"),
        chestExercise("Lever One-Arm Chest Press", "lever-one-arm-chest-press.gif"),
        chestExercise("Standing One Arm Chest Stretch", "standing-one-arm-chest-stretch.gif"),
        chestExercise("Single-Arm Medicine Ball Push-Up", "single-arm-medicine-ball-push-up.gif"),
        chestExercise("Stability Ball Decline Push-Up", "stability-ball-decline-push-up.gif"),
        chestExercise("Dumbbell Pullover On Stability Ball", "dumbbell-pullover-on-stability-ball.gif"),
        chestExercise("Stability Ball Push-Up", "stability-ball-push-up.gif"),
        chestExercise("Dumbbell Decline One-Arm Hammer Press", "dumbbell-decline-one-arm-hammer-press.gif"),
        chestExercise("Pike Push-up", "pike-push-up.gif"),
        chestExercise("Weighted Push-up", "weighted-push-up.gif"),
        chestExercise("Push-Up Plus", "push-up-plus.gif"),
        chestExercise("Single-Arm Push-up", "single-arm-push-up.gif"),
        chestExercise("One-Arm Kettlebell Chest Press", "one-arm-kettlebell-chest-press.gif"),
        chestExercise("Kettlebell Chest Press on the Floor", "kettlebell-chest-press-on-the-floor.gif"),
        chestExercise("Wide Grip Bench Press", "wide-grip-bench-press.gif"),
        chestExercise("Decline Barbell Bench Press", "decline-barbell-bench-press.gif"),
        chestExercise("One Arm Push Ups With Support", "one-arm-push-ups-with-support.gif"),
        chestExercise("Band Standing Chest Press", "band-standing-chest-press.gif"),
        chestExercise("Seated Chest Stretch", "seated-chest-stretch.gif"),
        chestExercise("Foam Roller Chest Stretch", "foam-roller-chest-stretch.gif"),
        chestExercise("Foam Roller Front Shoulder and Chest", "foam-roller-front-shoulder-and-chest.gif"),
        chestExercise("Assisted Reverse Stretch (Chest And Shoulder)", "assisted-reverse-stretch-chest-and-shoulder.gif"),
        chestExercise("Lying Upper Body Rotation", "lying-upper-body-rotation.gif"),
        chestExercise("Lever Decline Chest Press", "lever-decline-chest-press.gif"),
        chestExercise("Fish Pose", "fish-pose.gif"),
        chestExercise("Barbell One Arm Floor Press", "barbell-one-arm-floor-press.gif"),
        chestExercise("Incline Chest Press Machine", "incline-chest-press-machine.gif"),
        chestExercise("Incline Cable Fly", "incline-cable-fly.gif"),
        chestExercise("Reverse Chest Stretch", "reverse-chest-stretch.gif"),
        chestExercise("Kneeling Landmine Press", "kneeling-landmine-press.gif"),
        chestExercise("Pike Push-Up Between Chairs", "pike-push-up-between-chairs.gif"),
        chestExercise("Back Slaps Wrap Around Stretch", "back-slaps-wrap-around-stretch.gif"),
        chestExercise("Reaction Ball Throw", "reaction-ball-throw.gif"),
        chestExercise("Seated Cable Chest Press", "seated-cable-chest-press.gif"),
        chestExercise("Seated Cable Close Grip Chest Press", "seated-cable-close-grip-chest-press.gif"),
        chestExercise("Cable Half Kneeling Pallof Press", "cable-half-kneeling-pallof-press.gif"),
        chestExercise("Chest and Front of Shoulder Stretch", "chest-and-front-of-shoulder-stretch.gif"),
        chestExercise("Forearm Push-up", "forearm-push-up.gif"),
        chestExercise("Banded Shoulder Adduction", "banded-shoulder-adduction.gif"),
        chestExercise("Band Alternate Incline Chest Press", "band-alternate-incline-chest-press.gif"),
        chestExercise("Incline Close-Grip Bench Press", "incline-close-grip-bench-press.gif"),
        chestExercise("Close Grip Bench Press", "close-grip-bench-press.gif"),
        chestExercise("Diamond Push-up", "diamond-push-up.gif"),
        chestExercise("Push-Up", "push-up.gif"),
        chestExercise("Hammer Press", "hammer-press.gif"),
        chestExercise("Chest Press Machine", "chest-press-machine.gif"),
        chestExercise("Corner Wall Stretch", "corner-wall-stretch.gif"),
        chestExercise("Barbell Floor Press", "barbell-floor-press.gif"),
        chestExercise("Landmine Floor Chest Fly", "landmine-floor-chest-fly.gif"),
        chestExercise("Decline Hammer Press", "decline-hammer-press.gif"),
        chestExercise("Close-Grip Reverse Bench Press", "close-grip-reverse-bench-press.gif"),
        chestExercise("Wide-Grip Reverse Bench Press", "wide-grip-reverse-bench-press.gif"),
        chestExercise("Close Grip Knee Push-up", "close-grip-knee-push-up.gif"),
        chestExercise("Push-up With Rotation", "push-up-with-rotation.gif"),
        chestExercise("Supine Medicine Ball Chest Throw", "supine-medicine-ball-chest-throw.gif"),
        chestExercise("Reverse Dips", "reverse-dips.gif"),
        chestExercise("Trx Chest Press", "trx-chest-press.gif"),
        chestExercise("Dumbbell Straight Arm Pullover", "dumbbell-straight-arm-pullover.gif"),
        chestExercise("Trx Chest Fly", "trx-chest-fly.gif"),
        chestExercise("Doorway Pec and Shoulder Stretch", "doorway-pec-and-shoulder-stretch.gif"),
        chestExercise("Kettlebell Renegade Row", "kettlebell-renegade-row.gif"),
        chestExercise("Push-Up to Renegade Row", "push-up-to-renegade-row.gif"),
        chestExercise("Modified Hindu Push-up", "modified-hindu-push-up.gif"),
        chestExercise("Knuckle Push-Up", "knuckle-push-up.gif"),
        chestExercise("Full Planche Push-Up", "full-planche-push-up.gif"),
        chestExercise("Finger Push-up", "finger-push-up.gif"),
        chestExercise("Chest Tap Push-up", "chest-tap-push-up.gif"),
        chestExercise("Kettlebell Deep Push-Up", "kettlebell-deep-push-up.gif"),
        chestExercise("Archer Push-Up", "archer-push-up.gif"),
        chestExercise("One Leg Push-Up", "one-leg-push-up.gif"),
        chestExercise("Bosu Ball Push-Up", "bosu-ball-push-up.gif"),
        chestExercise("Resistance Band Alternating Chest Fly", "resistance-band-alternating-chest-fly.gif"),
        chestExercise("Dumbbell Reverse Grip 30 Degrees Incline Bench Press", "dumbbell-reverse-grip-30-degrees-incline-bench-press.gif"),
        chestExercise("Incline Landmine Press", "incline-landmine-press.gif"),
        chestExercise("Ring Dips", "ring-dips.gif"),
        chestExercise("Cobra Push-up", "cobra-push-up.gif"),
        chestExercise("Shoulder Tap Push-up", "shoulder-tap-push-up.gif"),
        chestExercise("Single Arm Raise Push-up", "single-arm-raise-push-up.gif"),
        chestExercise("Suspended Push-Up", "suspended-push-up.gif"),
        chestExercise("Close-grip Dumbbell Push-Up", "close-grip-dumbbell-push-up.gif"),
        chestExercise("Medicine Ball Push-Up", "medicine-ball-push-up.gif"),
        chestExercise("Single-Arm Push-Up on a Medicine Ball", "single-arm-push-up-on-a-medicine-ball.gif"),
        chestExercise("Weighted Vest Push-up", "weighted-vest-push-up.gif"),
        chestExercise("Medicine Ball Overhead Throw", "medicine-ball-overhead-throw.gif"),
        chestExercise("Standing Medicine Ball Chest Pass", "standing-medicine-ball-chest-pass.gif"),
        chestExercise("One Arm Medicine Ball Slam", "one-arm-medicine-ball-slam.gif"),
        chestExercise("Standing Incline Chest Press With Resistance Band", "standing-incline-chest-press-with-resistance-band.gif"),
        chestExercise("Middle Chest Fly With Resistance Band", "middle-chest-fly-with-resistance-band.gif"),
        chestExercise("Kneeling Incline Press (Gymstick)", "kneeling-incline-press-gymstick.gif"),
        chestExercise("Low Chest Fly With Resistance Band", "low-chest-fly-with-resistance-band.gif"),
        chestExercise("High Chest Fly With Resistance Band", "high-chest-fly-with-resistance-band.gif"),
        chestExercise("Decline Push-up", "decline-push-up.gif"),
    )

    /**
     * seed-ის ვერსია → იმ პარტიაში შემავალი ვარჯიშები.
     * გასაღები არის ის [CURRENT_VERSION], რომელზეც ეს პარტია პირველად დაემატა.
     */
    private val batches: Map<Int, List<WorkoutListEntry>> = mapOf(
        1 to neck,
        2 to trapezius,
        3 to chest,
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

    private fun chestExercise(name: String, imageFile: String) = WorkoutListEntry(
        name = name,
        muscleGroup = "Chest",
        imageUri = "$ASSET_BASE/chest/$imageFile"
    )
}
