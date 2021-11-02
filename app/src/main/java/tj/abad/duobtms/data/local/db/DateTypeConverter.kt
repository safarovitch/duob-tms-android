package tj.abad.duobtms.data.local.db

import androidx.room.TypeConverter
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class DateTypeConverter {

    @TypeConverter
    fun toLocalDateTime(value: Long?): LocalDateTime? = if (value != null)
        Instant.ofEpochMilli(value).atZone(ZoneId.systemDefault())
            .toLocalDateTime() else null

    @TypeConverter
    fun toLong(value: LocalDateTime?): Long? =
        value?.atZone(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
}
