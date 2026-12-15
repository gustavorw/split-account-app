package com.grw.split_account.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "split_participant",
    primaryKeys = ["split_id", "person_id"],
    foreignKeys = [
        ForeignKey(
            entity = SplitEntity::class,
            parentColumns = ["id"],
            childColumns = ["split_id"],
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
        Index(value = ["split_id"]),
        Index(value = ["person_id"])
    ]
)
data class SplitParticipantEntity(
    @ColumnInfo(name = "split_id")
    val splitId: Long,

    @ColumnInfo(name = "person_id")
    val personId: Long
)
