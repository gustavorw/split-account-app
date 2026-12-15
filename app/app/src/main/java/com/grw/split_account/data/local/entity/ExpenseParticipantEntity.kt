package com.grw.split_account.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "expense_participant",
    primaryKeys = ["expense_id", "person_id"],
    foreignKeys = [
        ForeignKey(
            entity = ExpenseEntity::class,
            parentColumns = ["id"],
            childColumns = ["expense_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PersonEntity::class,
            parentColumns = ["id"],
            childColumns = ["person_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["expense_id"]),
        Index(value = ["person_id"])
    ]
)
data class ExpenseParticipantEntity(
    @ColumnInfo(name = "expense_id")
    val expenseId: Long,

    @ColumnInfo(name = "person_id")
    val personId: Long
)
