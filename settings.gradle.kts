rootProject.name = "sample"

val prefix: String = rootProject.name

include("$prefix-api")
include("$prefix-core")
include("$prefix-plugin")
include("$prefix-publish")
