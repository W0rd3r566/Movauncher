package org.w0rd3r.movauncher.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import org.w0rd3r.movauncher.data.search.AndroidPermissionChecker
import org.w0rd3r.movauncher.data.search.AppSearchProvider
import org.w0rd3r.movauncher.data.search.CalculatorSearchProvider
import org.w0rd3r.movauncher.data.search.ContactDataSource
import org.w0rd3r.movauncher.data.search.ContactSearchProvider
import org.w0rd3r.movauncher.data.search.ContentResolverContactDataSource
import org.w0rd3r.movauncher.data.search.PermissionChecker
import org.w0rd3r.movauncher.data.search.PrivateSpaceSearchProvider
import org.w0rd3r.movauncher.data.search.SearchProvider
import org.w0rd3r.movauncher.data.search.SettingsSearchProvider

@Module
@InstallIn(SingletonComponent::class)
abstract class SearchModule {
    @Binds @IntoSet abstract fun appProvider(p: AppSearchProvider): SearchProvider
    @Binds @IntoSet abstract fun settingsProvider(p: SettingsSearchProvider): SearchProvider
    @Binds @IntoSet abstract fun contactProvider(p: ContactSearchProvider): SearchProvider
    @Binds @IntoSet abstract fun calcProvider(p: CalculatorSearchProvider): SearchProvider
    @Binds @IntoSet abstract fun privateSpaceProvider(p: PrivateSpaceSearchProvider): SearchProvider

    @Binds abstract fun contactDataSource(impl: ContentResolverContactDataSource): ContactDataSource
    @Binds abstract fun permissionChecker(impl: AndroidPermissionChecker): PermissionChecker
}
