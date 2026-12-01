package com.example.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.model.AppSnapshot
import com.example.model.CommunityEvent
import com.example.model.UserAccount
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File

class LocalStorageRepository(private val context: Context) {
  private val prefs = context.getSharedPreferences("neighbournet_local_storage", Context.MODE_PRIVATE)
  private val moshi: Moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
  private val snapshotAdapter = moshi.adapter(AppSnapshot::class.java)

  fun loadSnapshot(): AppSnapshot {
    val raw = prefs.getString(KEY_SNAPSHOT, null)
    if (raw != null) {
      runCatching { snapshotAdapter.fromJson(raw) }.getOrNull()?.let { return it }
    }
    val initial = SampleData.createInitialSnapshot()
    saveSnapshot(initial)
    return initial
  }

  fun saveSnapshot(snapshot: AppSnapshot) {
    val json = snapshotAdapter.toJson(snapshot)
    prefs.edit().putString(KEY_SNAPSHOT, json).apply()
  }

  fun resetToDemoData(): AppSnapshot {
    val fresh = SampleData.createInitialSnapshot()
    saveSnapshot(fresh)
    return fresh
  }

  fun buildUserDataJson(user: UserAccount, snapshot: AppSnapshot): String {
    val payload = mapOf(
      "aboutDemo" to "NeighbourNet local prototype export. No real personal data.",
      "community" to "Greenview Residency, Block B",
      "user" to user,
      "postsAuthored" to snapshot.posts.filter { it.authorId == user.id },
      "savedPosts" to snapshot.posts.filter { it.saved },
      "helpRequestsAuthored" to snapshot.helpRequests.filter { it.authorId == user.id },
      "rsvpedEvents" to snapshot.events.filter { user.id in it.rsvpUserIds }.map { it.title },
      "volunteerHours" to snapshot.volunteerLogs.filter { it.userId == user.id },
    )
    return moshi.adapter<Map<String, Any?>>(Map::class.java).indent("  ").toJson(payload)
  }

  fun shareUserDataJson(user: UserAccount, snapshot: AppSnapshot): Result<Unit> = runCatching {
    val json = buildUserDataJson(user, snapshot)
    val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
    val outFile = File(exportDir, "neighbournet_my_data_${user.id}.json")
    outFile.writeText(json)
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "application/json"
      putExtra(Intent.EXTRA_STREAM, uri)
      putExtra(Intent.EXTRA_SUBJECT, "NeighbourNet Data Export (${user.name})")
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(Intent.createChooser(intent, "Export NeighbourNet Data").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
  }

  fun exportEventToCalendar(event: CommunityEvent): Result<Unit> = runCatching {
    val ics = buildString {
      appendLine("BEGIN:VCALENDAR")
      appendLine("VERSION:2.0")
      appendLine("PRODID:-//NeighbourNet//Greenview Residency//EN")
      appendLine("BEGIN:VEVENT")
      appendLine("UID:${event.id}@neighbournet.demo")
      appendLine("DTSTAMP:20261124T120000Z")
      appendLine("DTSTART:${event.startIsoUtc}")
      appendLine("DTEND:${event.endIsoUtc}")
      appendLine("SUMMARY:${event.title}")
      appendLine("LOCATION:${event.location}, Greenview Residency")
      appendLine("DESCRIPTION:${event.description.replace("\n", " ")}")
      appendLine("END:VEVENT")
      appendLine("END:VCALENDAR")
    }
    val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
    val safeName = event.title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
    val outFile = File(exportDir, "${safeName}.ics")
    outFile.writeText(ics)
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    val intent = Intent(Intent.ACTION_VIEW).apply {
      setDataAndType(uri, "text/calendar")
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val chooser = Intent.createChooser(intent, "Add Event to Calendar (.ics)").apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(chooser)
  }

  private companion object {
    const val KEY_SNAPSHOT = "app_snapshot_v1"
  }
}
