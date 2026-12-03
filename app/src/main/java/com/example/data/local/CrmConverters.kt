package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.AppointmentMotive
import com.example.data.model.CoBorrowerCreditType
import com.example.data.model.CoBorrowerRelation
import com.example.data.model.CreditSufficiency
import com.example.data.model.CreditType
import com.example.data.model.LeadSource
import com.example.data.model.ProspectStatus

class CrmConverters {
    @TypeConverter
    fun fromLeadSource(value: LeadSource): String = value.name

    @TypeConverter
    fun toLeadSource(value: String): LeadSource =
        runCatching { LeadSource.valueOf(value) }.getOrDefault(LeadSource.WHATSAPP)

    @TypeConverter
    fun fromCreditType(value: CreditType): String = value.name

    @TypeConverter
    fun toCreditType(value: String): CreditType =
        runCatching { CreditType.valueOf(value) }.getOrDefault(CreditType.INFONAVIT)

    @TypeConverter
    fun fromCreditSufficiency(value: CreditSufficiency): String = value.name

    @TypeConverter
    fun toCreditSufficiency(value: String): CreditSufficiency =
        runCatching { CreditSufficiency.valueOf(value) }.getOrDefault(CreditSufficiency.TO_VERIFY)

    @TypeConverter
    fun fromCoBorrowerRelation(value: CoBorrowerRelation?): String? = value?.name

    @TypeConverter
    fun toCoBorrowerRelation(value: String?): CoBorrowerRelation? =
        value?.let { runCatching { CoBorrowerRelation.valueOf(it) }.getOrNull() }

    @TypeConverter
    fun fromCoBorrowerCreditType(value: CoBorrowerCreditType?): String? = value?.name

    @TypeConverter
    fun toCoBorrowerCreditType(value: String?): CoBorrowerCreditType? =
        value?.let { runCatching { CoBorrowerCreditType.valueOf(it) }.getOrNull() }

    @TypeConverter
    fun fromProspectStatus(value: ProspectStatus): String = value.name

    @TypeConverter
    fun toProspectStatus(value: String): ProspectStatus =
        runCatching { ProspectStatus.valueOf(value) }.getOrDefault(ProspectStatus.NUEVO)

    @TypeConverter
    fun fromAppointmentMotives(value: List<AppointmentMotive>): String =
        value.joinToString("|") { it.name }

    @TypeConverter
    fun toAppointmentMotives(value: String): List<AppointmentMotive> {
        if (value.isBlank()) return emptyList()
        return value.split("|").mapNotNull { token ->
            runCatching { AppointmentMotive.valueOf(token.trim()) }.getOrNull()
        }
    }
}
