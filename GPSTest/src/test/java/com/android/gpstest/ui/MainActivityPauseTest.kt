/*
 * Copyright (C) 2026 Sean J. Barbeau
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.android.gpstest.ui

import kotlinx.coroutines.Job
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MainActivityPauseTest {

    @Test
    fun pauseBeforeBindCancelsCollectorAndSkipsDeferredSubscribe() {
        val locationFlow = Job()
        var unsubscribed = false
        var subscribed = false

        // gpsStart() launched the collector while the service bind is still pending
        assertTrue(locationFlow.isActive)

        stopGnssWhenLeavingForeground(
            isChangingConfigurations = false,
            runInBackground = false,
            gpsStop = { locationFlow.cancel() },
            unsubscribe = { unsubscribed = true }
        )

        subscribeIfLocationFlowActive(locationFlow) {
            subscribed = true
        }

        assertTrue(unsubscribed)
        assertFalse(locationFlow.isActive)
        assertFalse(subscribed)
    }

    @Test
    fun bindBeforePauseSubscribesThenPauseUnsubscribes() {
        val locationFlow = Job()
        var unsubscribed = false
        var subscribed = false

        subscribeIfLocationFlowActive(locationFlow) {
            subscribed = true
        }
        assertTrue(subscribed)
        assertTrue(locationFlow.isActive)

        stopGnssWhenLeavingForeground(
            isChangingConfigurations = false,
            runInBackground = false,
            gpsStop = { locationFlow.cancel() },
            unsubscribe = { unsubscribed = true }
        )

        assertTrue(unsubscribed)
        assertFalse(locationFlow.isActive)
    }

    @Test
    fun configurationChangeLeavesTrackingActive() {
        val locationFlow = Job()
        var stopped = false
        var unsubscribed = false
        var subscribed = false

        stopGnssWhenLeavingForeground(
            isChangingConfigurations = true,
            runInBackground = false,
            gpsStop = { stopped = true },
            unsubscribe = { unsubscribed = true }
        )
        subscribeIfLocationFlowActive(locationFlow) {
            subscribed = true
        }

        assertFalse(stopped)
        assertFalse(unsubscribed)
        assertTrue(locationFlow.isActive)
        assertTrue(subscribed)
    }

    @Test
    fun backgroundTrackingLeavesTrackingActive() {
        val locationFlow = Job()
        var stopped = false
        var unsubscribed = false
        var subscribed = false

        stopGnssWhenLeavingForeground(
            isChangingConfigurations = false,
            runInBackground = true,
            gpsStop = { stopped = true },
            unsubscribe = { unsubscribed = true }
        )
        subscribeIfLocationFlowActive(locationFlow) {
            subscribed = true
        }

        assertFalse(stopped)
        assertFalse(unsubscribed)
        assertTrue(locationFlow.isActive)
        assertTrue(subscribed)
    }

    @Test
    fun activeCollectorTriggersSubscribeOnBind() {
        val locationFlow = Job()
        var subscribed = false

        subscribeIfLocationFlowActive(locationFlow) {
            subscribed = true
        }

        assertTrue(locationFlow.isActive)
        assertTrue(subscribed)
    }
}
