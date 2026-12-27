package net.thunderbird.core.featureflag.inject.qualifier

/**
 * Qualifier for dependency injection to distinguish between different implementation types.
 *
 * Used to differentiate between in-memory and local implementations when
 * injecting dependencies through a dependency injection framework.
 */
enum class InjectQualifier { InMemory, Local }

internal const val FEATURE_FLAG_JSON_QUALIFIER =
    "net.thunderbird.core.featureflag.inject.qualifier.FEATURE_FLAG_JSON_QUALIFIER"
