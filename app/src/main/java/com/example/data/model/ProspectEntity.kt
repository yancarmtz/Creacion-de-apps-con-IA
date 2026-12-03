package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prospects")
data class ProspectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fullName: String,
    val countryCode: String = "+52",
    val phoneNumber: String,
    val propertyInterest: String = "",
    val leadSource: LeadSource = LeadSource.WHATSAPP,
    val creditType: CreditType = CreditType.INFONAVIT,
    val creditSufficiency: CreditSufficiency = CreditSufficiency.TO_VERIFY,
    val budgetAmountMxn: Double = 0.0,
    val isJointCredit: Boolean = false,
    val coBorrowerRelation: CoBorrowerRelation? = null,
    val coBorrowerCreditType: CoBorrowerCreditType? = null,
    val nssOrCurp: String = "",
    val appointmentDate: String? = null, // yyyy-MM-dd
    val appointmentTime: String? = null, // HH:mm
    val appointmentMotives: List<AppointmentMotive> = emptyList(),
    val status: ProspectStatus = ProspectStatus.NUEVO,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
