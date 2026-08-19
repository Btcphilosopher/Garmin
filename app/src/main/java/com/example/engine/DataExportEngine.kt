package com.example.engine

import com.example.data.model.ActivityEntity
import com.example.data.model.TelemetrySampleEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DataExportEngine {

    private val isoFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    fun exportToGpx(activity: ActivityEntity, samples: List<TelemetrySampleEntity>): String {
        val sb = StringBuilder()
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
        sb.append("<gpx version=\"1.1\" creator=\"Garmin Apex Sports Platform 2030\" xmlns=\"http://www.topografix.com/GPX/1/1\">\n")
        sb.append("  <metadata>\n")
        sb.append("    <name>${escapeXml(activity.title)}</name>\n")
        sb.append("    <time>${isoFormatter.format(Date(activity.timestamp))}</time>\n")
        sb.append("  </metadata>\n")
        sb.append("  <trk>\n")
        sb.append("    <name>${escapeXml(activity.title)}</name>\n")
        sb.append("    <type>${activity.sportType}</type>\n")
        sb.append("    <trkseg>\n")

        for (s in samples) {
            sb.append("      <trkpt lat=\"${s.latitude}\" lon=\"${s.longitude}\">\n")
            sb.append("        <ele>${s.altitudeMeters}</ele>\n")
            sb.append("        <time>${isoFormatter.format(Date(s.timestampMs))}</time>\n")
            sb.append("        <extensions>\n")
            sb.append("          <hr>${s.heartRate}</hr>\n")
            sb.append("          <cad>${s.cadenceRpm}</cad>\n")
            sb.append("          <power>${s.powerWatts}</power>\n")
            sb.append("        </extensions>\n")
            sb.append("      </trkpt>\n")
        }

        sb.append("    </trkseg>\n")
        sb.append("  </trk>\n")
        sb.append("</gpx>")
        return sb.toString()
    }

    fun exportToTcx(activity: ActivityEntity, samples: List<TelemetrySampleEntity>): String {
        val sb = StringBuilder()
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
        sb.append("<TrainingCenterDatabase xmlns=\"http://www.garmin.com/xmlschemas/TrainingCenterDatabase/v2\">\n")
        sb.append("  <Activities>\n")
        sb.append("    <Activity Sport=\"${activity.sportType}\">\n")
        sb.append("      <Id>${isoFormatter.format(Date(activity.timestamp))}</Id>\n")
        sb.append("      <Lap StartTime=\"${isoFormatter.format(Date(activity.timestamp))}\">\n")
        sb.append("        <TotalTimeSeconds>${activity.durationSeconds}</TotalTimeSeconds>\n")
        sb.append("        <DistanceMeters>${activity.distanceMeters}</DistanceMeters>\n")
        sb.append("        <MaximumSpeed>${activity.maxSpeedKmh / 3.6f}</MaximumSpeed>\n")
        sb.append("        <Calories>${activity.caloriesBurned}</Calories>\n")
        sb.append("        <AverageHeartRateBpm><Value>${activity.avgHeartRate}</Value></AverageHeartRateBpm>\n")
        sb.append("        <MaximumHeartRateBpm><Value>${activity.maxHeartRate}</Value></MaximumHeartRateBpm>\n")
        sb.append("        <Track>\n")

        for (s in samples) {
            sb.append("          <Trackpoint>\n")
            sb.append("            <Time>${isoFormatter.format(Date(s.timestampMs))}</Time>\n")
            sb.append("            <Position>\n")
            sb.append("              <LatitudeDegrees>${s.latitude}</LatitudeDegrees>\n")
            sb.append("              <LongitudeDegrees>${s.longitude}</LongitudeDegrees>\n")
            sb.append("            </Position>\n")
            sb.append("            <AltitudeMeters>${s.altitudeMeters}</AltitudeMeters>\n")
            sb.append("            <DistanceMeters>${s.distanceMeters}</DistanceMeters>\n")
            sb.append("            <HeartRateBpm><Value>${s.heartRate}</Value></HeartRateBpm>\n")
            sb.append("            <Cadence>${s.cadenceRpm}</Cadence>\n")
            sb.append("          </Trackpoint>\n")
        }

        sb.append("        </Track>\n")
        sb.append("      </Lap>\n")
        sb.append("    </Activity>\n")
        sb.append("  </Activities>\n")
        sb.append("</TrainingCenterDatabase>")
        return sb.toString()
    }

    fun exportToCsv(activity: ActivityEntity, samples: List<TelemetrySampleEntity>): String {
        val sb = StringBuilder()
        sb.append("timestamp_iso,latitude,longitude,altitude_m,distance_m,speed_mps,heart_rate,cadence_rpm,power_watts\n")
        for (s in samples) {
            sb.append("${isoFormatter.format(Date(s.timestampMs))},${s.latitude},${s.longitude},${s.altitudeMeters},${s.distanceMeters},${s.speedMps},${s.heartRate},${s.cadenceRpm},${s.powerWatts}\n")
        }
        return sb.toString()
    }

    fun exportToJson(activity: ActivityEntity, samples: List<TelemetrySampleEntity>): String {
        val sb = StringBuilder()
        sb.append("{\n")
        sb.append("  \"id\": ${activity.id},\n")
        sb.append("  \"title\": \"${escapeJson(activity.title)}\",\n")
        sb.append("  \"sportType\": \"${activity.sportType}\",\n")
        sb.append("  \"durationSeconds\": ${activity.durationSeconds},\n")
        sb.append("  \"distanceMeters\": ${activity.distanceMeters},\n")
        sb.append("  \"avgHeartRate\": ${activity.avgHeartRate},\n")
        sb.append("  \"maxHeartRate\": ${activity.maxHeartRate},\n")
        sb.append("  \"trainingLoadScore\": ${activity.trainingLoadScore},\n")
        sb.append("  \"samplesCount\": ${samples.size}\n")
        sb.append("}")
        return sb.toString()
    }

    private fun escapeXml(str: String) = str.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    private fun escapeJson(str: String) = str.replace("\"", "\\\"")
}
