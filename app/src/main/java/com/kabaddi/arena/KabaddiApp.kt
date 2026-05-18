package com.kabaddi.arena

import android.app.Application
import com.kabaddi.arena.data.db.KabaddiDatabase
import com.kabaddi.arena.data.repository.KabaddiRepository

class KabaddiApp : Application() {
    val database by lazy { KabaddiDatabase.getDatabase(this) }
    val repository by lazy {
        KabaddiRepository(database.matchDao(), database.eventDao())
    }
}
