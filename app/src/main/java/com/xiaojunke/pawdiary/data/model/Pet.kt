package com.xiaojunke.pawdiary.data.model

/**
 * 宠物档案。
 * [avatar] 存应用私有目录里的图片绝对路径，没设置时为空串。
 */
data class Pet(
    val id: Long = 0L,
    val username: String,
    val name: String,
    val species: Int = SPECIES_CAT,
    val breed: String = "",
    val gender: Int = GENDER_UNKNOWN,
    val birthday: String = "",
    val avatar: String = "",
    val createdAt: Long = 0L
) {
    companion object {
        const val SPECIES_CAT = 1
        const val SPECIES_DOG = 2
        const val SPECIES_OTHER = 3

        const val GENDER_UNKNOWN = 0
        const val GENDER_MALE = 1
        const val GENDER_FEMALE = 2
    }
}
