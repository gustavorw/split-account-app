package com.grw.split_account.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.grw.split_account.data.local.entity.ExpenseEntity
import com.grw.split_account.data.local.entity.SplitEntity

data class SplitWithExpenses(
    @Embedded
    val split: SplitEntity,

    @Relation(
        entity = ExpenseEntity::class,
        parentColumn = "id",
        entityColumn = "split_id"
    )
    val expenses: List<ExpenseWithParticipants>
)
