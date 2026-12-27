package app.agcclean.patches.photos

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

private open class TrashFingerprint(marker: String) : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L", "Z", "Z", "Z"),
    strings = listOf("confirm_move_to_trash", marker),
)

private object TrashOrDeleteEverywhereFingerprint : TrashFingerprint("delete_everywhere")

private object TrashSelectedMediaFingerprint : TrashFingerprint("selected_media")

@Suppress("unused")
val skipTrashConfirmationPatch = patch(
    name = "Skip trash confirmation",
    description = "Moves photos to the trash without asking first. They can still be restored from the trash.",
    default = true,
) {
    compatibleWith(GOOGLE_PHOTOS)

    execute {
        // The first boolean parameter says that the user has already confirmed.
        listOf(TrashOrDeleteEverywhereFingerprint, TrashSelectedMediaFingerprint).forEach {
            it.method.addInstruction(0, "const/4 p3, 0x1")
        }
    }
}
