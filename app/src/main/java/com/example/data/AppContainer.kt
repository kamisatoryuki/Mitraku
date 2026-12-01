package com.example.data

import com.example.data.repository.AuthRepository
import com.example.data.repository.BusinessRepository
import com.example.data.repository.GlobalChatRepository
import com.example.data.repository.MediaRepository
import com.example.data.repository.OfferRepository
import com.example.data.repository.ProfileRepository
import com.example.data.repository.RequestRepository
import com.example.data.repository.SeventAiRepository
import com.example.data.supabase.SupabaseProvider

object AppContainer {
  val authRepository: AuthRepository by lazy { AuthRepository(SupabaseProvider.client) }
  val profileRepository: ProfileRepository by lazy { ProfileRepository(SupabaseProvider.client) }
  val businessRepository: BusinessRepository by lazy { BusinessRepository(SupabaseProvider.client) }
  val offerRepository: OfferRepository by lazy {
    OfferRepository(SupabaseProvider.client, profileRepository)
  }
  val requestRepository: RequestRepository by lazy {
    RequestRepository(
      client = SupabaseProvider.client,
      offerRepository = offerRepository,
      businessRepository = businessRepository,
      profileRepository = profileRepository,
    )
  }
  val globalChatRepository: GlobalChatRepository by lazy {
    GlobalChatRepository(SupabaseProvider.client, profileRepository)
  }
  val mediaRepository: MediaRepository by lazy { MediaRepository(SupabaseProvider.client) }
  val aiRepository: SeventAiRepository by lazy { SeventAiRepository() }
}
