package tj.abad.duobtms.data.local.db

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.TypeConverter
import java.sql.Timestamp
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.*

class DateTypeConverter {

    @TypeConverter
    fun toLocalDateTime(value: Long): LocalDateTime = Instant.ofEpochMilli(value).atZone(ZoneId.systemDefault()).toLocalDateTime()

    @TypeConverter
    fun toLong(value: LocalDateTime): Long =  value.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
}
