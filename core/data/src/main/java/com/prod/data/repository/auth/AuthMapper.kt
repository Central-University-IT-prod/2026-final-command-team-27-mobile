package com.prod.data.repository.auth

import com.prod.data.remote.PhotoUrlResolver
import com.prod.data.remote.generated.models.AuthTokensData
import com.prod.data.remote.generated.models.Gender
import com.prod.data.remote.generated.models.MyProfile
import com.prod.data.remote.generated.models.UserProfile
import com.prod.domain.auth.model.Session
import com.prod.domain.profile.model.Profile
import com.prod.domain.profile.model.Gender as DomainGender

internal object AuthMapper {

    fun authDataToSession(api: AuthTokensData): Session = Session(
        token = api.token,
        userId = api.userId,
        onboardingComplete = api.onboardingComplete
    )

    fun profileToDomain(api: MyProfile, photoUrlResolver: PhotoUrlResolver? = null): Profile = Profile(
        id = api.id,
        email = api.email,
        name = api.name,
        birthDate = api.birthDate,
        gender = myProfileGenderToDomain(api.gender),
        lookingFor = api.lookingFor.map { myProfileLookingForToDomain(it) },
        streak = api.streak,
        onboardingComplete = api.onboardingComplete,
        createdAt = api.createdAt,
        age = api.age,
        bio = api.bio,
        photoUrl = photoUrlResolver?.resolve(api.photoUrl) ?: api.photoUrl,
        selectedTags = api.selectedTags
    )

    fun userProfileToDomain(api: UserProfile, photoUrlResolver: PhotoUrlResolver? = null): Profile = Profile(
        id = api.id,
        email = api.email,
        name = api.name ?: "",
        birthDate = api.birthDate ?: kotlinx.datetime.LocalDate(2000, 1, 1),
        gender = api.gender?.let { userProfileGenderToDomain(it) } ?: DomainGender.MALE,
        lookingFor = api.lookingFor.map { userProfileLookingForToDomain(it) },
        streak = api.streak,
        onboardingComplete = api.onboardingComplete,
        createdAt = api.createdAt,
        age = api.age,
        bio = api.bio,
        photoUrl = photoUrlResolver?.resolve(api.photoUrl) ?: api.photoUrl
    )

    fun genderToDomain(api: Gender): DomainGender = when (api) {
        Gender.MALE -> DomainGender.MALE
        Gender.FEMALE -> DomainGender.FEMALE
    }

    fun genderToApi(domain: DomainGender): Gender = when (domain) {
        DomainGender.MALE -> Gender.MALE
        DomainGender.FEMALE -> Gender.FEMALE
    }

    private fun myProfileGenderToDomain(api: MyProfile.Gender): DomainGender = when (api) {
        MyProfile.Gender.MALE -> DomainGender.MALE
        MyProfile.Gender.FEMALE -> DomainGender.FEMALE
    }

    private fun myProfileLookingForToDomain(api: MyProfile.LookingFor): DomainGender = when (api) {
        MyProfile.LookingFor.MALE -> DomainGender.MALE
        MyProfile.LookingFor.FEMALE -> DomainGender.FEMALE
    }

    private fun userProfileGenderToDomain(api: UserProfile.Gender): DomainGender = when (api) {
        UserProfile.Gender.MALE -> DomainGender.MALE
        UserProfile.Gender.FEMALE -> DomainGender.FEMALE
    }

    private fun userProfileLookingForToDomain(api: UserProfile.LookingFor): DomainGender = when (api) {
        UserProfile.LookingFor.MALE -> DomainGender.MALE
        UserProfile.LookingFor.FEMALE -> DomainGender.FEMALE
    }
}
