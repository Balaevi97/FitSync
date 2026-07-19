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
 * ანიმირებული WebP ფორმატში (GIF-ზე მსუბუქი, იგივე ანიმაცია) და იტვირთება
 * `file:///android_asset/...` URI-ით. Coil-ს (ImageDecoderDecoder, API 28+)
 * ანიმირებული WebP-ის მხარდაჭერა native-ად აქვს [com.example.fitsync.WorkoutApplication]-ში,
 * დამატებითი კონფიგურაცია არ სჭირდება.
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
        neckExercise("Weighted Lateral Neck Flexion", "weighted-lateral-neck-flexion.webp"),
        neckExercise("Weighted Lying Neck Extension (Neck Harness)", "weighted-lying-neck-extension-harness.webp"),
        neckExercise("Weighted Lying Neck Flexion (Neck Harness)", "weighted-lying-neck-flexion-harness.webp"),
        neckExercise("Gittleson Shrug", "gittleson-shrug.webp"),
        neckExercise("Diagonal Neck Stretch", "diagonal-neck-stretch.webp"),
        neckExercise("Neck Rotation Stretch", "neck-rotation-stretch.webp"),
        neckExercise("Neck Flexion Stretch", "neck-flexion-stretch.webp"),
        neckExercise("Neck Extension Stretch", "neck-extension-stretch.webp"),
        neckExercise("Side Neck Stretch", "side-neck-stretch.webp"),
        neckExercise("Side Push Neck Stretch", "side-push-neck-stretch.webp"),
        neckExercise("Front and Back Neck Stretch", "front-and-back-neck-stretch.webp"),
        neckExercise("Chin Tuck", "chin-tuck.webp"),
        neckExercise("Prone Cervical Extension", "prone-cervical-extension.webp"),
        neckExercise("Kneeling Neck Stretch", "kneeling-neck-stretch.webp"),
        neckExercise("Weighted Neck Harness Extension", "weighted-neck-harness-extension.webp"),
        neckExercise("Lying Weighted Neck Flexion", "lying-weighted-neck-flexion.webp"),
        neckExercise("Lying Weighted Neck Extension", "lying-weighted-neck-extension.webp"),
        neckExercise("Lever Neck Right Side Flexion (plate loaded)", "lever-neck-right-side-flexion.webp"),
        neckExercise("Lever Neck Extension (plate loaded)", "lever-neck-extension.webp"),
        neckExercise("Cable Seated Neck Flexion with head harness", "cable-seated-neck-flexion.webp"),
        neckExercise("Cable Seated Neck Extension with head harness", "cable-seated-neck-extension.webp"),
        neckExercise("Sphinx Stretch", "sphinx-stretch.webp"),
        neckExercise("Floor Hyperextension", "floor-hyperextension.webp"),
        neckExercise("Bhujangasana (Cobra Abdominal Stretch)", "cobra-abdominal-stretch.webp"),
        neckExercise("Fish Pose", "fish-pose.webp"),
        neckExercise("Superman", "superman.webp"),
    )

    /** ტრაპეციის ვარჯიშები (წყარო: fitnessprogramer.com/exercise-primary-muscle/trapezius) */
    private val trapezius: List<WorkoutListEntry> = listOf(
        trapeziusExercise("Overhead Shrug", "overhead-shrug.webp"),
        trapeziusExercise("Gittleson Shrug", "gittleson-shrug.webp"),
        trapeziusExercise("45 Degree Incline Dumbbell Row", "45-degree-incline-dumbbell-row.webp"),
        trapeziusExercise("Dumbbell Shrug", "dumbbell-shrug.webp"),
        trapeziusExercise("Cable Shrug", "cable-shrug.webp"),
        trapeziusExercise("Barbell Shrug", "barbell-shrug.webp"),
        trapeziusExercise("Behind The Back Barbell Shrug", "behind-the-back-barbell-shrug.webp"),
        trapeziusExercise("Dumbbell Incline Shrug", "dumbbell-incline-shrug.webp"),
        trapeziusExercise("Prone Incline Shrug", "prone-incline-shrug.webp"),
        trapeziusExercise("Lever Shrug", "lever-shrug.webp"),
        trapeziusExercise("Rear Delt Fly Machine", "rear-delt-fly-machine.webp"),
        trapeziusExercise("Lever Gripless Shrug", "lever-gripless-shrug.webp"),
        trapeziusExercise("Cable Rear Delt Fly", "cable-rear-delt-fly.webp"),
        trapeziusExercise("Bent Over Lateral Raise", "bent-over-lateral-raise.webp"),
        trapeziusExercise("Cable Upright Row", "cable-upright-row.webp"),
        trapeziusExercise("Face Pull", "face-pull.webp"),
        trapeziusExercise("Half Kneeling High Cable Row Rope", "half-kneeling-high-cable-row-rope.webp"),
        trapeziusExercise("Dumbbell Raise", "dumbbell-raise.webp"),
        trapeziusExercise("Dumbbell Upright Row", "dumbbell-upright-row.webp"),
        trapeziusExercise("Bodyweight Military Press", "bodyweight-military-press.webp"),
        trapeziusExercise("Kneeling High Pulley Row", "kneeling-high-pulley-row.webp"),
        trapeziusExercise("Ez Bar Upright Row", "ez-bar-upright-row.webp"),
        trapeziusExercise("Band Pull-Apart", "band-pull-apart.webp"),
        trapeziusExercise("Bent Over Reverse Cable Fly", "bent-over-reverse-cable-fly.webp"),
        trapeziusExercise("Bent-Over Barbell Reverse Raise", "bent-over-barbell-reverse-raise.webp"),
        trapeziusExercise("Barbell Rear Delt Raise", "barbell-rear-delt-raise.webp"),
        trapeziusExercise("Smith Machine Shrug", "smith-machine-shrug.webp"),
        trapeziusExercise("Incline Dumbbell Reverse Fly", "incline-dumbbell-reverse-fly.webp"),
        trapeziusExercise("Incline Dumbbell Y-Raise", "incline-dumbbell-y-raise.webp"),
        trapeziusExercise("Dumbbell Incline T-Raise", "dumbbell-incline-t-raise.webp"),
        trapeziusExercise("Swimming", "swimming.webp"),
        trapeziusExercise("Bent Over Rear Delt Fly (Gymstick)", "bent-over-rear-delt-fly-gymstick.webp"),
        trapeziusExercise("Scapular Protraction and Retraction", "scapular-protraction-and-retraction.webp"),
        trapeziusExercise("Cross Cable Face Pull", "cross-cable-face-pull.webp"),
        trapeziusExercise("Elbow Reverse Push-Up", "elbow-reverse-push-up.webp"),
        trapeziusExercise("Scapula Dips", "scapula-dips.webp"),
        trapeziusExercise("Push-Up Plus", "push-up-plus.webp"),
        trapeziusExercise("Seated Ballerina Exercise", "seated-ballerina.webp"),
        trapeziusExercise("Seated Scapular Retraction Exercise", "seated-scapular-retraction.webp"),
        trapeziusExercise("Foam Roller Rhomboids", "foam-roller-rhomboids.webp"),
        trapeziusExercise("Foam Roller Upper Back", "foam-roller-upper-back.webp"),
        trapeziusExercise("Scapula Pull-up", "scapula-pull-up.webp"),
        trapeziusExercise("Serratus Wall Slide With Foam Roller", "serratus-wall-slide-foam-roller.webp"),
        trapeziusExercise("Dip Shrugs (Serratus Shrugs)", "dip-shrugs.webp"),
        trapeziusExercise("Wide Grip Barbell Bent Over Row Plus", "wide-grip-barbell-bent-over-row-plus.webp"),
        trapeziusExercise("Wide Grip Alternate Barbell Bent Over Row Plus", "wide-grip-alternate-barbell-bent-over-row-plus.webp"),
        trapeziusExercise("One-Arm Dumbbell Upright Row", "one-arm-dumbbell-upright-row.webp"),
        trapeziusExercise("Cable Y Raise", "cable-y-raise.webp"),
        trapeziusExercise("Barbell Upright Row", "barbell-upright-row.webp"),
        trapeziusExercise("Resistance Band Bent Over Rear Delt Fly", "resistance-band-bent-over-rear-delt-fly.webp"),
        trapeziusExercise("Resistance Band Pull Apart", "resistance-band-pull-apart.webp"),
        trapeziusExercise("Single Arm Upright Row (Gymstick)", "single-arm-upright-row-gymstick.webp"),
        trapeziusExercise("Face Pull With Resistance Band", "face-pull-with-resistance-band.webp"),
    )

    /** მკერდის ვარჯიშები (წყარო: fitnessprogramer.com/exercise-primary-muscle/chest) */
    private val chest: List<WorkoutListEntry> = listOf(
        chestExercise("Bench Press", "bench-press.webp"),
        chestExercise("Arm Scissors", "arm-scissors.webp"),
        chestExercise("Incline Chest Fly Machine", "incline-chest-fly-machine.webp"),
        chestExercise("Pec Deck Fly", "pec-deck-fly.webp"),
        chestExercise("Dumbbell Pullover", "dumbbell-pullover.webp"),
        chestExercise("Low Cable Crossover", "low-cable-crossover.webp"),
        chestExercise("High Cable Crossover", "high-cable-crossover.webp"),
        chestExercise("Cable Upper Chest Crossovers", "cable-upper-chest-crossovers.webp"),
        chestExercise("Incline Barbell Bench Press", "incline-barbell-bench-press.webp"),
        chestExercise("Dumbbell Fly", "dumbbell-fly.webp"),
        chestExercise("Dumbbell Bench Press", "dumbbell-bench-press.webp"),
        chestExercise("Cable Crossover", "cable-crossover.webp"),
        chestExercise("One-Arm Cable Chest Press", "one-arm-cable-chest-press.webp"),
        chestExercise("Single-Arm Cable Crossover", "single-arm-cable-crossover.webp"),
        chestExercise("Incline Dumbbell Fly", "incline-dumbbell-fly.webp"),
        chestExercise("Incline Dumbbell Press", "incline-dumbbell-press.webp"),
        chestExercise("Reverse Grip Incline Dumbbell Press", "reverse-grip-incline-dumbbell-press.webp"),
        chestExercise("Machine Fly", "machine-fly.webp"),
        chestExercise("Decline Dumbbell Press", "decline-dumbbell-press.webp"),
        chestExercise("Lever Incline Chest Press", "lever-incline-chest-press.webp"),
        chestExercise("Chest Dips", "chest-dips.webp"),
        chestExercise("Assisted Chest Dip", "assisted-chest-dip.webp"),
        chestExercise("Lying Cable Fly", "lying-cable-fly.webp"),
        chestExercise("Drop Push-Up", "drop-push-up.webp"),
        chestExercise("Inner Chest Press Machine", "inner-chest-press-machine.webp"),
        chestExercise("Decline Dumbbell Fly", "decline-dumbbell-fly.webp"),
        chestExercise("Incline Dumbbell Hammer Press", "incline-dumbbell-hammer-press.webp"),
        chestExercise("Dumbbell Upward Fly", "dumbbell-upward-fly.webp"),
        chestExercise("Narrow Grip Wall Push-Up", "narrow-grip-wall-push-up.webp"),
        chestExercise("Shoulder Stretch Behind The Back", "shoulder-stretch-behind-the-back.webp"),
        chestExercise("Barbell Pullover", "barbell-pullover.webp"),
        chestExercise("Lying Cable Pullover", "lying-cable-pullover.webp"),
        chestExercise("Decline Chest Press Machine", "decline-chest-press-machine.webp"),
        chestExercise("Lying Chest Press Machine", "lying-chest-press-machine.webp"),
        chestExercise("Wall Push-up", "wall-push-up.webp"),
        chestExercise("Smith Machine Hex Press", "smith-machine-hex-press.webp"),
        chestExercise("Close-grip Incline Dumbbell Press", "close-grip-incline-dumbbell-press.webp"),
        chestExercise("Kneeling Push-up", "kneeling-push-up.webp"),
        chestExercise("Decline Cable Fly", "decline-cable-fly.webp"),
        chestExercise("Smith Machine Bench Press", "smith-machine-bench-press.webp"),
        chestExercise("Smith Machine Incline Bench Press", "smith-machine-incline-bench-press.webp"),
        chestExercise("Parallel Bar Dips", "parallel-bar-dips.webp"),
        chestExercise("Back and Pec Stretch", "back-and-pec-stretch.webp"),
        chestExercise("Lever Incline Hammer Chest Press", "lever-incline-hammer-chest-press.webp"),
        chestExercise("Lever Crossovers", "lever-crossovers.webp"),
        chestExercise("Reverse Grip Dumbbell Bench Press", "reverse-grip-dumbbell-bench-press.webp"),
        chestExercise("Lever Chest Press", "lever-chest-press.webp"),
        chestExercise("Incline Push-up", "incline-push-up.webp"),
        chestExercise("Svend Press", "svend-press.webp"),
        chestExercise("Reverse Push-up", "reverse-push-up.webp"),
        chestExercise("Alternate Dumbbell Bench Press", "alternate-dumbbell-bench-press.webp"),
        chestExercise("Close-Grip Dumbbell Press", "close-grip-dumbbell-press.webp"),
        chestExercise("Clap Push-Up", "clap-push-up.webp"),
        chestExercise("Above Head Chest Stretch", "above-head-chest-stretch.webp"),
        chestExercise("Dynamic Chest Stretch", "dynamic-chest-stretch.webp"),
        chestExercise("Single Dumbbell Close-grip Press", "single-dumbbell-close-grip-press.webp"),
        chestExercise("Kneeling Diamond Push-Up", "kneeling-diamond-push-up.webp"),
        chestExercise("Dips Between Chairs", "dips-between-chairs.webp"),
        chestExercise("Push-up With Push-up Bars", "push-up-with-push-up-bars.webp"),
        chestExercise("Smith Machine Decline Bench Press", "smith-machine-decline-bench-press.webp"),
        chestExercise("One Arm Decline Cable Fly", "one-arm-decline-cable-fly.webp"),
        chestExercise("Korean Dips", "korean-dips.webp"),
        chestExercise("Straight Bar Dip", "straight-bar-dip.webp"),
        chestExercise("Dumbbell One Arm Reverse Grip Press", "dumbbell-one-arm-reverse-grip-press.webp"),
        chestExercise("Lever One-Arm Chest Press", "lever-one-arm-chest-press.webp"),
        chestExercise("Standing One Arm Chest Stretch", "standing-one-arm-chest-stretch.webp"),
        chestExercise("Single-Arm Medicine Ball Push-Up", "single-arm-medicine-ball-push-up.webp"),
        chestExercise("Stability Ball Decline Push-Up", "stability-ball-decline-push-up.webp"),
        chestExercise("Dumbbell Pullover On Stability Ball", "dumbbell-pullover-on-stability-ball.webp"),
        chestExercise("Stability Ball Push-Up", "stability-ball-push-up.webp"),
        chestExercise("Dumbbell Decline One-Arm Hammer Press", "dumbbell-decline-one-arm-hammer-press.webp"),
        chestExercise("Pike Push-up", "pike-push-up.webp"),
        chestExercise("Weighted Push-up", "weighted-push-up.webp"),
        chestExercise("Push-Up Plus", "push-up-plus.webp"),
        chestExercise("Single-Arm Push-up", "single-arm-push-up.webp"),
        chestExercise("One-Arm Kettlebell Chest Press", "one-arm-kettlebell-chest-press.webp"),
        chestExercise("Kettlebell Chest Press on the Floor", "kettlebell-chest-press-on-the-floor.webp"),
        chestExercise("Wide Grip Bench Press", "wide-grip-bench-press.webp"),
        chestExercise("Decline Barbell Bench Press", "decline-barbell-bench-press.webp"),
        chestExercise("One Arm Push Ups With Support", "one-arm-push-ups-with-support.webp"),
        chestExercise("Band Standing Chest Press", "band-standing-chest-press.webp"),
        chestExercise("Seated Chest Stretch", "seated-chest-stretch.webp"),
        chestExercise("Foam Roller Chest Stretch", "foam-roller-chest-stretch.webp"),
        chestExercise("Foam Roller Front Shoulder and Chest", "foam-roller-front-shoulder-and-chest.webp"),
        chestExercise("Assisted Reverse Stretch (Chest And Shoulder)", "assisted-reverse-stretch-chest-and-shoulder.webp"),
        chestExercise("Lying Upper Body Rotation", "lying-upper-body-rotation.webp"),
        chestExercise("Lever Decline Chest Press", "lever-decline-chest-press.webp"),
        chestExercise("Fish Pose", "fish-pose.webp"),
        chestExercise("Barbell One Arm Floor Press", "barbell-one-arm-floor-press.webp"),
        chestExercise("Incline Chest Press Machine", "incline-chest-press-machine.webp"),
        chestExercise("Incline Cable Fly", "incline-cable-fly.webp"),
        chestExercise("Reverse Chest Stretch", "reverse-chest-stretch.webp"),
        chestExercise("Kneeling Landmine Press", "kneeling-landmine-press.webp"),
        chestExercise("Pike Push-Up Between Chairs", "pike-push-up-between-chairs.webp"),
        chestExercise("Back Slaps Wrap Around Stretch", "back-slaps-wrap-around-stretch.webp"),
        chestExercise("Reaction Ball Throw", "reaction-ball-throw.webp"),
        chestExercise("Seated Cable Chest Press", "seated-cable-chest-press.webp"),
        chestExercise("Seated Cable Close Grip Chest Press", "seated-cable-close-grip-chest-press.webp"),
        chestExercise("Cable Half Kneeling Pallof Press", "cable-half-kneeling-pallof-press.webp"),
        chestExercise("Chest and Front of Shoulder Stretch", "chest-and-front-of-shoulder-stretch.webp"),
        chestExercise("Forearm Push-up", "forearm-push-up.webp"),
        chestExercise("Banded Shoulder Adduction", "banded-shoulder-adduction.webp"),
        chestExercise("Band Alternate Incline Chest Press", "band-alternate-incline-chest-press.webp"),
        chestExercise("Incline Close-Grip Bench Press", "incline-close-grip-bench-press.webp"),
        chestExercise("Close Grip Bench Press", "close-grip-bench-press.webp"),
        chestExercise("Diamond Push-up", "diamond-push-up.webp"),
        chestExercise("Push-Up", "push-up.webp"),
        chestExercise("Hammer Press", "hammer-press.webp"),
        chestExercise("Chest Press Machine", "chest-press-machine.webp"),
        chestExercise("Corner Wall Stretch", "corner-wall-stretch.webp"),
        chestExercise("Barbell Floor Press", "barbell-floor-press.webp"),
        chestExercise("Landmine Floor Chest Fly", "landmine-floor-chest-fly.webp"),
        chestExercise("Decline Hammer Press", "decline-hammer-press.webp"),
        chestExercise("Close-Grip Reverse Bench Press", "close-grip-reverse-bench-press.webp"),
        chestExercise("Wide-Grip Reverse Bench Press", "wide-grip-reverse-bench-press.webp"),
        chestExercise("Close Grip Knee Push-up", "close-grip-knee-push-up.webp"),
        chestExercise("Push-up With Rotation", "push-up-with-rotation.webp"),
        chestExercise("Supine Medicine Ball Chest Throw", "supine-medicine-ball-chest-throw.webp"),
        chestExercise("Reverse Dips", "reverse-dips.webp"),
        chestExercise("Trx Chest Press", "trx-chest-press.webp"),
        chestExercise("Dumbbell Straight Arm Pullover", "dumbbell-straight-arm-pullover.webp"),
        chestExercise("Trx Chest Fly", "trx-chest-fly.webp"),
        chestExercise("Doorway Pec and Shoulder Stretch", "doorway-pec-and-shoulder-stretch.webp"),
        chestExercise("Kettlebell Renegade Row", "kettlebell-renegade-row.webp"),
        chestExercise("Push-Up to Renegade Row", "push-up-to-renegade-row.webp"),
        chestExercise("Modified Hindu Push-up", "modified-hindu-push-up.webp"),
        chestExercise("Knuckle Push-Up", "knuckle-push-up.webp"),
        chestExercise("Full Planche Push-Up", "full-planche-push-up.webp"),
        chestExercise("Finger Push-up", "finger-push-up.webp"),
        chestExercise("Chest Tap Push-up", "chest-tap-push-up.webp"),
        chestExercise("Kettlebell Deep Push-Up", "kettlebell-deep-push-up.webp"),
        chestExercise("Archer Push-Up", "archer-push-up.webp"),
        chestExercise("One Leg Push-Up", "one-leg-push-up.webp"),
        chestExercise("Bosu Ball Push-Up", "bosu-ball-push-up.webp"),
        chestExercise("Resistance Band Alternating Chest Fly", "resistance-band-alternating-chest-fly.webp"),
        chestExercise("Dumbbell Reverse Grip 30 Degrees Incline Bench Press", "dumbbell-reverse-grip-30-degrees-incline-bench-press.webp"),
        chestExercise("Incline Landmine Press", "incline-landmine-press.webp"),
        chestExercise("Ring Dips", "ring-dips.webp"),
        chestExercise("Cobra Push-up", "cobra-push-up.webp"),
        chestExercise("Shoulder Tap Push-up", "shoulder-tap-push-up.webp"),
        chestExercise("Single Arm Raise Push-up", "single-arm-raise-push-up.webp"),
        chestExercise("Suspended Push-Up", "suspended-push-up.webp"),
        chestExercise("Close-grip Dumbbell Push-Up", "close-grip-dumbbell-push-up.webp"),
        chestExercise("Medicine Ball Push-Up", "medicine-ball-push-up.webp"),
        chestExercise("Single-Arm Push-Up on a Medicine Ball", "single-arm-push-up-on-a-medicine-ball.webp"),
        chestExercise("Weighted Vest Push-up", "weighted-vest-push-up.webp"),
        chestExercise("Medicine Ball Overhead Throw", "medicine-ball-overhead-throw.webp"),
        chestExercise("Standing Medicine Ball Chest Pass", "standing-medicine-ball-chest-pass.webp"),
        chestExercise("One Arm Medicine Ball Slam", "one-arm-medicine-ball-slam.webp"),
        chestExercise("Standing Incline Chest Press With Resistance Band", "standing-incline-chest-press-with-resistance-band.webp"),
        chestExercise("Middle Chest Fly With Resistance Band", "middle-chest-fly-with-resistance-band.webp"),
        chestExercise("Kneeling Incline Press (Gymstick)", "kneeling-incline-press-gymstick.webp"),
        chestExercise("Low Chest Fly With Resistance Band", "low-chest-fly-with-resistance-band.webp"),
        chestExercise("High Chest Fly With Resistance Band", "high-chest-fly-with-resistance-band.webp"),
        chestExercise("Decline Push-up", "decline-push-up.webp"),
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
