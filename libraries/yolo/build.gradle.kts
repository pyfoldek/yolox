/*
 * Copyright (c) 2026 YoloX contributors.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 * Please see LICENSE files in the repository root for full details.
 */

import extension.testCommonDependencies

plugins {
    id("io.element.android-compose-library")
}

android {
    namespace = "io.element.android.libraries.yolo"
}

dependencies {
    implementation(libs.androidx.corektx)
    implementation(libs.coroutines.core)
    testCommonDependencies(libs)
}
