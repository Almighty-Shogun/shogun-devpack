package ms.shogun.devpack.files.actions

import ms.shogun.devpack.files.BaseFixedTemplateFileAction

/**
 * Creates a fixed-name CODEOWNERS file.
 *
 * @author Almighty-Shogun
 * @since 1.0.0
 */
class CodeownersFileAction : BaseFixedTemplateFileAction(
    "template.kind.codeowners",
    "CODEOWNERS",
    "CODEOWNERS"
)
