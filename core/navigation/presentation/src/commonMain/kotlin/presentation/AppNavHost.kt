package com.msoula.hobbymatchmaker.core.navigation.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.padding
import com.msoula.hobbymatchmaker.core.design.util.isWideWindow
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.msoula.hobbymatchmaker.core.authentication.domain.models.ProviderType
import com.msoula.hobbymatchmaker.core.design.Res
import com.msoula.hobbymatchmaker.core.design.social_capacity_reached
import com.msoula.hobbymatchmaker.core.design.atoms.MinimalDialog
import com.msoula.hobbymatchmaker.core.design.atoms.asStringSuspend
import com.msoula.hobbymatchmaker.core.design.models.MatchAnimationData
import com.msoula.hobbymatchmaker.core.design.reset_password
import com.msoula.hobbymatchmaker.core.design.util.NavigationDestination
import com.msoula.hobbymatchmaker.core.design.util.UiEvent
import com.msoula.hobbymatchmaker.core.login.presentation.clients.FacebookUIClientImpl
import com.msoula.hobbymatchmaker.core.login.presentation.signIn.SignInScreenContent
import com.msoula.hobbymatchmaker.core.login.presentation.signIn.SignInViewModel
import com.msoula.hobbymatchmaker.core.login.presentation.signIn.models.SocialClientsVM
import com.msoula.hobbymatchmaker.core.login.presentation.signUp.SignUpScreenContent
import com.msoula.hobbymatchmaker.core.login.presentation.signUp.SignUpViewModel
import com.msoula.hobbymatchmaker.core.navigation.presentation.models.SocialClients
import com.msoula.hobbymatchmaker.core.navigation.presentation.utils.NavigationCallbacks
import com.msoula.hobbymatchmaker.core.splashscreen.presentation.SplashScreenContent
import com.msoula.hobbymatchmaker.core.splashscreen.presentation.SplashViewModel
import com.msoula.hobbymatchmaker.features.profile.presentation.PickPseudoScreen
import com.msoula.hobbymatchmaker.features.profile.presentation.PickPseudoViewModel
import com.msoula.hobbymatchmaker.features.hub.presentation.HubContent
import com.msoula.hobbymatchmaker.features.hub.presentation.HubViewModel
import com.msoula.hobbymatchmaker.features.hub.presentation.models.HubEvent
import com.msoula.hobbymatchmaker.features.hub.presentation.models.HubSection
import com.msoula.hobbymatchmaker.features.moviedetail.presentation.MovieDetailContent
import com.msoula.hobbymatchmaker.features.moviedetail.presentation.MovieDetailViewModel
import com.msoula.hobbymatchmaker.features.moviedetail.presentation.models.VideoPlayerState
import com.msoula.hobbymatchmaker.features.movies.presentation.GuestLikesPromptDialog
import com.msoula.hobbymatchmaker.features.movies.presentation.MovieContent
import com.msoula.hobbymatchmaker.features.movies.presentation.MovieViewModel
import com.msoula.hobbymatchmaker.features.profile.presentation.UserProfileContent
import com.msoula.hobbymatchmaker.features.settings.presentation.SettingsContent
import com.msoula.hobbymatchmaker.features.settings.presentation.SettingsViewModel
import com.msoula.hobbymatchmaker.features.profile.presentation.UserProfileViewModel
import com.msoula.hobbymatchmaker.features.profile.presentation.models.UserProfileActions
import com.msoula.hobbymatchmaker.features.profile.presentation.models.UserProfileState
import com.msoula.hobbymatchmaker.features.social.presentation.SocialContent
import com.msoula.hobbymatchmaker.features.social.presentation.SocialGuestContent
import com.msoula.hobbymatchmaker.features.social.presentation.SocialViewModel
import com.msoula.hobbymatchmaker.core.design.util.UiState
import com.msoula.hobbymatchmaker.features.social.presentation.models.InviteStatusUiModel
import com.msoula.hobbymatchmaker.features.social.presentation.models.SocialUiEventModel
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private val VideoPlayerStateSaver = Saver<VideoPlayerState, List<Any>>(
    save = { state ->
        listOf(state.videoId, state.isVisible, state.isLoading)
    },
    restore = { list ->
        if (list.size >= 3) {
            VideoPlayerState(
                videoId = list[0] as? String ?: "",
                isVisible = list[1] as? Boolean ?: false,
                isLoading = list[2] as? Boolean ?: false
            )
        } else {
            VideoPlayerState.Initial
        }
    }
)

@Composable
fun AppNavHost(
    socialClients: SocialClients
) {
    val nav = rememberNavController()
    val navCallbacks = remember(nav) { NavigationCallbacks(nav) }
    val socialViewModel = koinViewModel<SocialViewModel>()

    NavHost(
        navController = nav,
        startDestination = Splash
    ) {
        composable<Splash> {
            val splashViewModel = koinViewModel<SplashViewModel>()
            val state by splashViewModel.state.collectAsStateWithLifecycle()

            SplashScreenContent(
                state = state,
                redirectToAuth = navCallbacks.navigateToAuthFromSplash,
                redirectToMovies = navCallbacks.navigateToMoviesFromSplash,
                redirectToPickPseudo = navCallbacks.navigateToPickPseudoFromSplash
            )
        }

        navigation<Auth>(startDestination = SignIn) {
            composable<SignIn> {
                val signInViewModel = koinViewModel<SignInViewModel> {
                    parametersOf(SocialClientsVM(socialClients.clients))
                }

                val signInState by signInViewModel.signInState.collectAsStateWithLifecycle()
                val formState by signInViewModel.formDataFlow.collectAsStateWithLifecycle()
                val dontAskCheckbox by signInViewModel.dontAskCheckboxValue.collectAsStateWithLifecycle()
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(Unit) {
                    signInViewModel.events.collect { event ->
                        when (event) {
                            is UiEvent.Navigate -> {
                                when (event.destination) {
                                    NavigationDestination.Movies -> navCallbacks.navigateToMoviesFromAuth()
                                    NavigationDestination.PickPseudo -> navCallbacks.navigateToPickPseudoFromAuth()
                                    NavigationDestination.SignUp -> nav.navigate(SignUp)
                                    else -> Unit
                                }
                            }

                            is UiEvent.ShowSnackBar -> {
                                snackbarHostState.showSnackbar(
                                    event.message.asStringSuspend()
                                )
                            }

                            is UiEvent.CloseDialog -> {
                                when (event.dialogName) {
                                    "reset_password" ->
                                        snackbarHostState.showSnackbar(
                                            getString(Res.string.reset_password)
                                        )
                                }
                            }

                            else -> Unit
                        }
                    }
                }

                SignInScreenContent(
                    onNavigate = { destination ->
                        when (destination) {
                            NavigationDestination.SignUp -> nav.navigate(SignUp)
                            else -> Unit
                        }
                    },
                    signInState = signInState,
                    formState = formState,
                    dontAskCheckbox = dontAskCheckbox,
                    onEvent = signInViewModel::onEvent,
                    snackBarHostState = snackbarHostState,
                    facebookUIClient = (socialClients
                        .clients[ProviderType.FACEBOOK] as? FacebookUIClientImpl)
                        ?.facebookUIClient
                )
            }

            composable<SignUp> {
                val signUpViewModel = koinViewModel<SignUpViewModel>()

                val registrationState by signUpViewModel.formDataFlow.collectAsStateWithLifecycle()
                val signUpState by signUpViewModel.signUpState.collectAsStateWithLifecycle()

                val snackBarHostState = remember { SnackbarHostState() }

                LaunchedEffect(Unit) {
                    signUpViewModel.events.collect { event ->
                        when (event) {
                            is UiEvent.ShowSnackBar ->
                                snackBarHostState.showSnackbar(event.message.asStringSuspend())

                            is UiEvent.Navigate -> {
                                when (event.destination) {
                                    NavigationDestination.Movies -> navCallbacks.navigateToMoviesFromAuth()
                                    NavigationDestination.PickPseudo -> navCallbacks.navigateToPickPseudoFromAuth()
                                    NavigationDestination.SignIn -> nav.popBackStack()
                                    else -> Unit
                                }
                            }

                            else -> Unit
                        }
                    }
                }

                SignUpScreenContent(
                    registrationState = registrationState,
                    signUpState = signUpState,
                    snackBarHostState = snackBarHostState,
                    onEvent = signUpViewModel::onEvent,
                    onNavigateToSignIn = { nav.popBackStack() }
                )
            }
        }

        composable<PickPseudo> {
            val pickPseudoViewModel = koinViewModel<PickPseudoViewModel>()
            val formState by pickPseudoViewModel.formState.collectAsStateWithLifecycle()
            val snackBarHostState = remember { SnackbarHostState() }

            LaunchedEffect(Unit) {
                pickPseudoViewModel.events.collect { event ->
                    when (event) {
                        is UiEvent.Navigate -> when (event.destination) {
                            NavigationDestination.Movies -> navCallbacks.navigateToMoviesFromPickPseudo()
                            NavigationDestination.SignIn -> navCallbacks.navigateAndClearToAuth()
                            else -> Unit
                        }

                        is UiEvent.ShowSnackBar ->
                            snackBarHostState.showSnackbar(event.message.asStringSuspend())

                        else -> Unit
                    }
                }
            }

            PickPseudoScreen(
                formState = formState,
                snackBarHostState = snackBarHostState,
                onEvent = pickPseudoViewModel::onEvent
            )
        }

        composable<Main> {
            // The same ViewModel instance as the Social screen, so the badge and the list never disagree
            val incomingInvitesState by socialViewModel.incomingInvites.collectAsStateWithLifecycle()
            val pendingInvitesCount = (incomingInvitesState as? UiState.Success)?.data
                ?.count { it.inviteStatus == InviteStatusUiModel.PENDING } ?: 0

            MainScaffold(
                navCallbacks = navCallbacks,
                pendingInvitesCount = pendingInvitesCount
            )
        }

        composable<MovieDetail> { backStackEntry ->
            val movieId = backStackEntry.toRoute<MovieDetail>().id
            val movieDetailViewModel = koinViewModel<MovieDetailViewModel>(
                key = "movieDetail-$movieId",
                parameters = { parametersOf(movieId) }
            )

            val movieDetailState by movieDetailViewModel.movieDetailState.collectAsStateWithLifecycle()
            val snackBarHostState = remember { SnackbarHostState() }
            var videoPlayerState by rememberSaveable(stateSaver = VideoPlayerStateSaver) {
                mutableStateOf(VideoPlayerState.Initial)
            }

            LaunchedEffect(Unit) {
                movieDetailViewModel.events.collect { event ->
                    when (event) {
                        is UiEvent.ShowSnackBar ->
                            snackBarHostState.showSnackbar(event.message.asStringSuspend())

                        is UiEvent.OnDataReady -> {
                            videoPlayerState = videoPlayerState.copy(
                                videoId = event.data,
                                isVisible = true
                            )
                        }

                        else -> {}
                    }
                }
            }

            MovieDetailContent(
                onNavigate = { destination ->
                    when (destination) {
                        NavigationDestination.Movies -> nav.popBackStack()
                        else -> return@MovieDetailContent
                    }
                },
                movieDetailState = movieDetailState,
                snackBarHostState = snackBarHostState,
                videoPlayerState = videoPlayerState,
                onVideoPlayerDismissed = {
                    videoPlayerState = videoPlayerState.copy(isVisible = false)
                },
                retryObservation = { movieDetailViewModel.retryObservation() },
                onEvent = movieDetailViewModel::onEvent
            )
        }

        composable<Profile> {
            val userProfileViewModel = koinViewModel<UserProfileViewModel>()
            val snackBarHostState = remember { SnackbarHostState() }

            val profileState by userProfileViewModel.screenState.collectAsStateWithLifecycle()
            val isEditMode by userProfileViewModel.isEditMode.collectAsStateWithLifecycle()
            val isSaving by userProfileViewModel.isSaving.collectAsStateWithLifecycle()
            val isDirty by userProfileViewModel.isDirty.collectAsStateWithLifecycle()
            val editableProfile by userProfileViewModel.editableProfile.collectAsStateWithLifecycle()

            LaunchedEffect(Unit) {
                userProfileViewModel.events.collect { event ->
                    when (event) {
                        is UiEvent.ShowSnackBar ->
                            snackBarHostState.showSnackbar(event.message.asStringSuspend())

                        is UiEvent.Navigate -> {
                            when (event.destination) {
                                NavigationDestination.SignIn -> navCallbacks.navigateAndClearToAuth()
                                else -> Unit
                            }
                        }

                        is UiEvent.OnDataReady -> {
                            when (event.data) {
                                "profile_updated" -> userProfileViewModel.closeEdition()
                            }
                        }

                        else -> Unit
                    }
                }
            }

            val userProfileActions = remember(userProfileViewModel) {
                UserProfileActions(
                    closeEdition = { userProfileViewModel.closeEdition() },
                    onNavigate = { destination ->
                        when (destination) {
                            NavigationDestination.SignUp -> navCallbacks.navigateAndClearToAuth()
                            NavigationDestination.Movies -> navCallbacks.navigateToMoviesFromProfile()
                            NavigationDestination.Settings -> navCallbacks.navigateToSettingsFromProfile()
                            is NavigationDestination.MovieDetail ->
                                navCallbacks.navigateToMovieDetailFromMoviesOrHub(destination.movieId)
                            else -> Unit
                        }
                    },
                    onEvent = userProfileViewModel::onEvent
                )
            }

            val userProfileState = remember(
                profileState,
                editableProfile,
                isEditMode,
                isSaving,
                isDirty
            ) {
                UserProfileState(
                    profileState = profileState,
                    editableProfile = editableProfile,
                    isEditMode = isEditMode,
                    isSaving = isSaving,
                    isDirty = isDirty
                )
            }

            UserProfileContent(
                snackBarHostState = snackBarHostState,
                userProfileState = userProfileState,
                userProfileActions = userProfileActions
            )
        }

        composable<Settings> {
            val settingsViewModel = koinViewModel<SettingsViewModel>()
            val appVersion by settingsViewModel.appVersion.collectAsStateWithLifecycle()
            val isDeleteAccountDialogVisible by settingsViewModel.isDeleteAccountDialogVisible
                .collectAsStateWithLifecycle()
            val isDeletingAccount by settingsViewModel.isDeletingAccount.collectAsStateWithLifecycle()
            val snackBarHostState = remember { SnackbarHostState() }

            LaunchedEffect(Unit) {
                settingsViewModel.events.collect { event ->
                    when (event) {
                        is UiEvent.ShowSnackBar ->
                            snackBarHostState.showSnackbar(event.message.asStringSuspend())

                        is UiEvent.Navigate -> {
                            when (event.destination) {
                                NavigationDestination.SignIn -> navCallbacks.navigateAndClearToAuth()
                                else -> Unit
                            }
                        }

                        else -> Unit
                    }
                }
            }

            SettingsContent(
                appVersion = appVersion,
                isDeleteAccountDialogVisible = isDeleteAccountDialogVisible,
                isDeletingAccount = isDeletingAccount,
                snackBarHostState = snackBarHostState,
                onBack = { nav.popBackStack() },
                onEvent = settingsViewModel::onEvent
            )
        }

        composable<Social> {
            val isGuest by socialViewModel.isGuest.collectAsStateWithLifecycle()
            if (isGuest) {
                SocialGuestContent(
                    onBack = { nav.popBackStack() },
                    onSignUp = { navCallbacks.navigateAndClearToAuth() }
                )
                return@composable
            }

            val circleMembers by socialViewModel.circleMembers.collectAsStateWithLifecycle()
            val sentInvites by socialViewModel.sentInvites.collectAsStateWithLifecycle()
            val busyInviteIds by socialViewModel.busyInviteIds.collectAsStateWithLifecycle()
            val incomingInvites by socialViewModel.incomingInvites.collectAsStateWithLifecycle()
            val inviteSearchResults by socialViewModel.searchResults.collectAsStateWithLifecycle()
            val inviteSearchStatus by socialViewModel.searchStatus.collectAsStateWithLifecycle()
            val snackBarHostState = remember { SnackbarHostState() }
            var capacityMessage by remember { mutableStateOf<String?>(null) }

            LaunchedEffect(Unit) {
                socialViewModel.events.collect { event ->
                    when (event) {
                        UiEvent.CapacityReached -> capacityMessage = getString(Res.string.social_capacity_reached)
                        is UiEvent.ShowSnackBar ->
                            snackBarHostState.showSnackbar(event.message.asStringSuspend())

                        else -> Unit
                    }
                }
            }

            capacityMessage?.let { message ->
                MinimalDialog(noDataText = message) { capacityMessage = null }
            }

            SocialContent(
                sentInvites = sentInvites,
                incomingInvites = incomingInvites,
                circleMembers = circleMembers,
                busyInviteIds = busyInviteIds,
                searchResults = inviteSearchResults,
                searchStatus = inviteSearchStatus,
                snackBarHostState = snackBarHostState,
                onBack = { nav.popBackStack() },
                onEvent = socialViewModel::onEvent
            )
        }
    }
}

@Composable
fun MainScaffold(
    navCallbacks: NavigationCallbacks,
    pendingInvitesCount: Int
) {
    val tabNavController = rememberNavController()
    val currentBackStack by tabNavController.currentBackStackEntryAsState()
    val currentDestination = currentBackStack?.destination

    val navigateToTab: (route: Any) -> Unit = remember(tabNavController) {
        { route ->
            tabNavController.navigate(route) {
                launchSingleTop = true
                restoreState = true
                popUpTo(tabNavController.graph.startDestinationId) {
                    saveState = true
                }
            }
        }
    }

    val isTabSelected: (MainTab) -> Boolean = { tab ->
        currentDestination?.route?.contains(tab.route::class.simpleName ?: "") == true
    }
    // Wide window (landscape...): the tabs move to a side rail so the screens keep their height
    val isWide = isWideWindow()

    Scaffold(
        bottomBar = {
            if (!isWide) {
                NavigationBar {
                    MainTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = isTabSelected(tab),
                            onClick = { navigateToTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        // The NavHost keeps its place in both layouts, so rotating keeps the screens' state
        Row(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (isWide) {
                NavigationRail(
                    containerColor = NavigationBarDefaults.containerColor,
                    // The scaffold padding already keeps the rail clear of the notch
                    windowInsets = WindowInsets(0)
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    MainTab.entries.forEach { tab ->
                        NavigationRailItem(
                            selected = isTabSelected(tab),
                            onClick = { navigateToTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            NavHost(
                navController = tabNavController,
                startDestination = Movies,
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                composable<Movies> {
                    val movieViewModel: MovieViewModel = koinViewModel()

                    val movieState by movieViewModel.movieScreenState.collectAsStateWithLifecycle()
                    val paginationState by movieViewModel.paginationState.collectAsStateWithLifecycle()
                    val guestLikesPrompt by movieViewModel.guestLikesPrompt.collectAsStateWithLifecycle()

                    val snackBarHostState = remember { SnackbarHostState() }

                    var matchingAnimationData by remember { mutableStateOf(MatchAnimationData.Empty) }

                    var matchAnimVisibility by remember {
                        mutableStateOf(false)
                    }

                    LaunchedEffect(Unit) {
                        movieViewModel.events.collect { event ->
                            when (event) {
                                is UiEvent.Navigate ->
                                    when (val dest = event.destination) {
                                        is NavigationDestination.MovieDetail -> navCallbacks.navigateToMovieDetailFromMoviesOrHub(
                                            dest.movieId
                                        )

                                        NavigationDestination.SignIn -> navCallbacks.navigateAndClearToAuth()
                                        else -> Unit
                                    }

                                is UiEvent.ShowSnackBar ->
                                    snackBarHostState.showSnackbar(event.message.asStringSuspend())

                                is UiEvent.ShowAnimation -> {
                                    matchAnimVisibility = true
                                    matchingAnimationData = event.data
                                }

                                else -> {}
                            }
                        }
                    }

                    guestLikesPrompt?.let { prompt ->
                        GuestLikesPromptDialog(prompt = prompt, onEvent = movieViewModel::onEvent)
                    }

                    MovieContent(
                        modifier = Modifier,
                        pendingInvitesCount = pendingInvitesCount,
                        movieState = movieState,
                        paginationState = paginationState,
                        matchingAnimationData = matchingAnimationData,
                        onNavigate = { destination ->
                            when (destination) {
                                NavigationDestination.Profile -> navCallbacks.navigateToProfileFromMovies()
                                NavigationDestination.Social -> navCallbacks.navigateToSocialFromMovies()
                                else -> Unit
                            }
                        },
                        snackBarHostState = snackBarHostState,
                        showMatchAnimation = matchAnimVisibility,
                        onEvent = movieViewModel::onEvent,
                        onLoadMore = movieViewModel::loadMore,
                        resetAnimation = { matchAnimVisibility = false }
                    )
                }

                composable<Hub> {
                    val hubViewModel: HubViewModel = koinViewModel()
                    val hubFavoriteMoviesState by hubViewModel.hubFavoriteMoviesState.collectAsStateWithLifecycle()
                    val hubRecentMatchesState by hubViewModel.hubRecentMatchesState.collectAsStateWithLifecycle()
                    val isGuest by hubViewModel.isGuest.collectAsStateWithLifecycle()
                    val showRecentMatchDetail by hubViewModel.showRecentMatchDetail.collectAsStateWithLifecycle()
                    val selectedMatch by hubViewModel.selectedMatch.collectAsStateWithLifecycle()
                    val selectedMatchMoviesState by hubViewModel.selectedMatchMoviesState.collectAsStateWithLifecycle()

                    HubContent(
                        hubFavoriteMovies = hubFavoriteMoviesState,
                        hubRecentMatches = hubRecentMatchesState,
                        isGuest = isGuest,
                        showRecentMatchDetail = showRecentMatchDetail,
                        observeFavoriteMovies = { hubViewModel.retryObservation(HubSection.FAVORITE_MOVIES) },
                        getRecentMatches = { hubViewModel.retryObservation(HubSection.RECENT_MATCHES) },
                        onModalDismissed = { hubViewModel.onEvent(HubEvent.OnModalDismissed) },
                        onMemberClicked = { hubViewModel.onEvent(HubEvent.OnRecentMatchClicked(it)) },
                        navigateToMoviesScreen = { navigateToTab(Movies) },
                        navigateToMovieDetail = { navCallbacks.navigateToMovieDetailFromMoviesOrHub(it) },
                        navigateToSocialScreen = { navCallbacks.navigateToSocialFromHub() },
                        navigateToSignUp = { navCallbacks.navigateAndClearToAuth() },
                        selectedMatch = selectedMatch,
                        selectedMatchMoviesState = selectedMatchMoviesState
                    )
                }
            }
        }
    }
}
