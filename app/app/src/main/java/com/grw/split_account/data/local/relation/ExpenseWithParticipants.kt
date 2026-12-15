package com.grw.split_account.data.local.relation

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.grw.split_account.data.local.entity.ExpenseEntity
import com.grw.split_account.data.local.entity.ExpenseParticipantEntity
import com.grw.split_account.data.local.entity.PersonEntity

data class ExpenseWithParticipants(
    @Embedded
    val expense: ExpenseEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = ExpenseParticipantEntity::class,
            parentColumn = "expense_id",
            entityColumn = "person_id"
        )
    )
    val participants: List<PersonEntity>
)
