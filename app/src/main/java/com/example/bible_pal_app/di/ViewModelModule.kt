package com.example.bible_pal_app.di

import com.example.bible_pal_app.data.repository.PrayerRepository
import com.example.bible_pal_app.presentation.auth.AuthViewModel
import com.example.bible_pal_app.presentation.home.HomeViewModel
import com.example.bible_pal_app.presentation.profile.ProfileViewModel
import com.example.bible_pal_app.presentation.profile.EditProfileViewModel
import com.example.bible_pal_app.presentation.profile.MyGroupsViewModel
import com.example.bible_pal_app.presentation.community.CommunityViewModel
import com.example.bible_pal_app.presentation.content.ContentViewModel
import com.example.bible_pal_app.presentation.content.ContentDetailViewModel
import com.example.bible_pal_app.presentation.shop.ShopViewModel
import com.example.bible_pal_app.presentation.shop.CartViewModel
import com.example.bible_pal_app.presentation.shop.ProductDetailViewModel
import com.example.bible_pal_app.presentation.prayers.MyPrayersViewModel
import com.example.bible_pal_app.presentation.prayers.AddPrayerViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    // Auth ViewModels
    viewModel { AuthViewModel(get()) }
    
    // Main ViewModels
    viewModel { HomeViewModel(get(), get(), get()) }
    viewModel { ProfileViewModel(get()) }
    viewModel { EditProfileViewModel(get()) }
    viewModel { MyGroupsViewModel(get(), get()) }
    viewModel { CommunityViewModel(get(), get(), get(), get()) }
    
    // Content ViewModels
    viewModel { ContentViewModel(get()) }
    viewModel { ContentDetailViewModel(get()) }
    
    // Shop ViewModels
    viewModel { ShopViewModel(get(), get()) }
    viewModel { CartViewModel(get(), get()) }
    viewModel { ProductDetailViewModel(get()) }
    
    // Prayer ViewModels
    viewModel { MyPrayersViewModel(get<PrayerRepository>(), get()) }
    viewModel { AddPrayerViewModel(get()) }
}
