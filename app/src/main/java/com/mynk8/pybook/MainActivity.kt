package com.mynk8.pybook

import android.app.Application
import com.mynk8.pybook.data.AppContainer
import com.mynk8.pybook.data.AppContainerImpl

//object Destinations {
//    const val HOME = "home"
//    const val NOTEBOOK = "notebook"
//}
//
//@Composable
//fun AppScreen() {
//    val navController = rememberNavController()
//    val backStackEntry = navController.currentBackStackEntryAsState()
//    val currentRoute = backStackEntry.value?.destination?.route
//
//    val canNavigateBack = currentRoute != Destinations.HOME
//
//    Scaffold(
//        topBar = {
//            PybookTopBar(
//                title = "Pybook",
//                canNavigateBack = canNavigateBack,
//                navigateUp = { navController.popBackStack() }
//            )
//        },
//        modifier = Modifier.fillMaxSize()
//    ) { innerPadding ->
//        AppNavHost(
//            navController = navController,
//            modifier = Modifier.padding(innerPadding)
//        )
//    }
//}
//
//@Composable
//fun AppNavHost(
//    navController: NavHostController,
//    modifier: Modifier = Modifier
//) {
//    NavHost(
//        navController = navController,
//        startDestination = Destinations.HOME,
//        modifier = modifier
//    ) {
//        composable(Destinations.HOME) {
//            HomeScreen(
//                onNavigateToDetail = { navController.navigate(Destinations.NOTEBOOK) }
//            )
//        }
//        composable(Destinations.NOTEBOOK) {
//            NotebookScreen()
//        }
//    }
//}
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun PybookTopBar(
//    title: String,
//    canNavigateBack: Boolean,
//    navigateUp: () -> Unit = {}
//) {
//    CenterAlignedTopAppBar(
//        title = { Text(text = title) },
//        navigationIcon = {
//            if (canNavigateBack) {
//                IconButton(onClick = navigateUp) {
//                    Icon(
//                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
//                        contentDescription = "Go back"
//                    )
//                }
//            }
//        }
//    )
//}
//
//@Composable
//fun HomeScreen(onNavigateToDetail: () -> Unit) {
//    Column(
//        modifier = Modifier.fillMaxSize(),
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.Center
//    ) {
//        Text(
//            text = "Home Screen Content",
//            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
//        )
//        Button(
//            onClick = onNavigateToDetail,
//            modifier = Modifier.padding(top = 16.dp)
//        ) {
//            Text("Go to Detail")
//        }
//    }
//}
//
//@Composable
//fun NotebookScreen() {
//
//    // Temporary sample list replace with proper ViewModel later
//    val cells = listOf(
//        Cell.CodeCell(
//            id = "1",
//            code = "print('Hello from cell 1')",
//            outputs = emptyList()
//        ),
//        Cell.CodeCell(
//            id = "2",
//            code = "x = 10\nx * 2",
//            outputs = emptyList()
//        )
//    )
//
//    LazyColumn(
//        verticalArrangement = Arrangement.spacedBy(16.dp),
//        modifier = Modifier.padding(16.dp)
//    ) {
//        items(cells.size) { idx ->
//            when (val cell = cells[idx]) {
//                // add soon
//                else -> CodeCellUI(cell)
//            }
//        }
//    }
//}
//
//
//@Preview(showBackground = true)
//@Composable
//fun HomeScreenPreview() {
//    MyApplicationTheme {
//        NotebookScreen()
//    }
//}


class PyBookApplication : Application() {

    lateinit var container: AppContainer
    override fun onCreate() {
        super.onCreate()
        container = AppContainerImpl(this)
    }
}