package com.snakeminimal.edition

import android.app.Application
import com.snakeminimal.edition.data.DataStoreUserDataRepository
import com.snakeminimal.edition.domain.UserDataRepository

class SnakeApplication : Application() {
    val userDataRepository: UserDataRepository by lazy { DataStoreUserDataRepository(this) }
}
