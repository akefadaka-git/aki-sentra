package com.aki.sentra.permissions

import androidx.test.core.app.ApplicationProvider
import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OwnerControlRepositoryTest {
    @Test
    fun ownerFeatureSwitchesPersistAndCanBeRevoked() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = OwnerControlRepository(context)

        repository.setEnabled(OwnerFeature.CONTACT_IMPORT, false)
        repository.setEnabled(OwnerFeature.CONTACT_IMPORT, true)
        assertTrue(repository.enabledFeatures.first().contains(OwnerFeature.CONTACT_IMPORT))

        repository.setEnabled(OwnerFeature.CONTACT_IMPORT, false)
        assertFalse(repository.enabledFeatures.first().contains(OwnerFeature.CONTACT_IMPORT))
    }
}
