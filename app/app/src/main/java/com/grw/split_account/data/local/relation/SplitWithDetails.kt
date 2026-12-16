package com.grw.split_account.data.local.relation

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.grw.split_account.data.local.entity.ExpenseEntity
import com.grw.split_account.data.local.entity.PersonEntity
import com.grw.split_account.data.local.entity.SplitEntity
import com.grw.split_account.data.local.entity.SplitParticipantEntity

data class SplitWithDetails(
    @Embedded
    val split: SplitEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = SplitParticipantEntity::class,
            parentColumn = "split_id",
            entityColumn = "person_id"
        )
    )
    val participants: List<PersonEntity>,

    @Relation(
        parentColumn = "id",
        entityColumn = "split_id"
    )
    val expenses: List<ExpenseEntity>
)
