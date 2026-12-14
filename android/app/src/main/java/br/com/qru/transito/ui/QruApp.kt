package br.com.qru.transito.ui
import br.com.qru.transito.domain.usecase.CatalogSearch
import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import br.com.qru.transito.R
import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import br.com.qru.transito.domain.model.SearchResult
import br.com.qru.transito.domain.model.OperationalReferencePublication
import br.com.qru.transito.data.repository.OperationalFichePackage
import br.com.qru.transito.data.repository.QruVideoCatalog
import br.com.qru.transito.data.repository.QruStudioIntegrity
import br.com.qru.transito.domain.model.OperationalReference
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.qru.transito.QruApplication
import br.com.qru.transito.ui.search.SearchViewModel
import br.com.qru.transito.ui.search.SearchViewModelFactory
import br.com.qru.transito.ui.theme.QruTheme
import java.util.Locale
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.google.gson.Gson

enum class QruTab(val label:String){CTB("CTB"),NORMAS("Normas"),BUSCA("QRU"),SITUACOES("Situações"),NOVIDADES("Novidades")}

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun QruApp(){
 QruTheme{
  var tab by rememberSaveable{mutableStateOf(QruTab.BUSCA)}
  var centralOpen by rememberSaveable { mutableStateOf(false) }
  var centralQuery by rememberSaveable { mutableStateOf<String?>(null) }
  fun goHome() { tab=QruTab.BUSCA; centralOpen=false;centralQuery=null }
  var support by rememberSaveable{mutableStateOf<String?>(null)}
  val newsContext=LocalContext.current
  val newsPreferences=remember(newsContext) { newsContext.getSharedPreferences("qru_news",android.content.Context.MODE_PRIVATE) }
  fun seenNews():Set<String> = runCatching { newsPreferences.getStringSet("seen_publications",emptySet()).orEmpty().toSet() }.getOrDefault(emptySet())
  var showStartupNews by rememberSaveable(CurrentQruNews.id) { mutableStateOf(shouldShowStartupNews(CurrentQruNews.id,seenNews())) }
  fun dismissStartupNews(dontShowAgain:Boolean) {
   if(dontShowAgain) newsPreferences.edit().putStringSet("seen_publications",seenNewsAfterDismissal(seenNews(),CurrentQruNews.id,true)).apply()
   showStartupNews=false
  }
  val tabStates=rememberSaveableStateHolder()
  val drawer=rememberDrawerState(DrawerValue.Closed)
  val scope=rememberCoroutineScope()
  ModalNavigationDrawer(drawerState=drawer,drawerContent={
   ModalDrawerSheet {
    Column(Modifier.padding(24.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
     QruWordmark(compact=true)
     Text("QUAL A SITUAÇÃO",style=MaterialTheme.typography.labelLarge)
    }
    NavigationDrawerItem(label={Text("Como usar")},selected=false,
     icon={Icon(Icons.Default.HelpOutline,null)},onClick={support="help";scope.launch{drawer.close()}})
    NavigationDrawerItem(label={Text("Biblioteca")},selected=false,
     icon={Icon(Icons.Default.MenuBook,null)},onClick={tab=QruTab.NORMAS;centralOpen=false;scope.launch{drawer.close()}})
    NavigationDrawerItem(label={Text("Sobre o QRU")},selected=false,
     icon={Icon(Icons.Default.Info,null)},onClick={support="about";scope.launch{drawer.close()}})
    TextButton(onClick={scope.launch{drawer.close()}},modifier=Modifier.padding(12.dp)){Text("FECHAR MENU")}
   }
  }){
   Scaffold(topBar={if(tab!=QruTab.BUSCA || centralOpen) { Surface(color=Color(0xFF081D32),modifier=Modifier.statusBarsPadding()) { Row(Modifier.fillMaxWidth().height(52.dp),verticalAlignment=Alignment.CenterVertically) { IconButton(onClick={goHome()},modifier=Modifier.testTag("home_top_left")) { Icon(Icons.Default.Home,contentDescription="Voltar à página inicial",tint=Color(0xFFD5E0E9)) }; Text("INÍCIO",color=Color(0xFFD5E0E9),style=MaterialTheme.typography.labelMedium) } } }},bottomBar={NavigationBar(containerColor=Color(0xFF0D1726)){
    QruTab.entries.forEach{item->NavigationBarItem(selected=tab==item,onClick={if(item==QruTab.BUSCA) { tab=QruTab.BUSCA;centralOpen=true } else {tab=item;centralOpen=false}},modifier=Modifier.testTag("tab_"+item.name).semantics { contentDescription = if(item==QruTab.BUSCA) "Abrir central QRU" else item.label },
     colors=NavigationBarItemDefaults.colors(indicatorColor=Color(0xFF173754),selectedIconColor=Color(0xFFD5E0E9),selectedTextColor=Color(0xFFD5E0E9),unselectedIconColor=Color(0xFF8EA8BF),unselectedTextColor=Color(0xFF8EA8BF)),
     icon={if(item==QruTab.BUSCA) Surface(shape=RoundedCornerShape(50),color=Color(0xFF081D32),border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFF6F8DA9)),modifier=Modifier.size(44.dp)) { Box(contentAlignment=Alignment.Center) { Text("Q",style=MaterialTheme.typography.headlineMedium.copy(fontWeight=FontWeight.Black,brush=Brush.verticalGradient(listOf(Color.White,Color(0xFFB7C9D9),Color(0xFF6B91AC),Color(0xFFE4F7FF))))) } } else Icon(when(item){QruTab.BUSCA->Icons.Default.Search;QruTab.CTB->Icons.Default.MenuBook;QruTab.NORMAS->Icons.Default.Gavel;QruTab.SITUACOES->Icons.Default.PlayCircle;QruTab.NOVIDADES->Icons.Default.NewReleases},item.label)},
     label={Text(item.label)})}
   }}){padding->Box(Modifier.padding(padding).fillMaxSize()){
    tabStates.SaveableStateProvider(tab.name) {
     if(centralOpen) QruCentral(onSearch={centralQuery=it;tab=QruTab.BUSCA;centralOpen=false}) else if(tab==QruTab.BUSCA) SearchHome(initialQuery=centralQuery,onMenu={scope.launch{drawer.open()}}) else CatalogPage(tab)
    }
   }}
  }
  if(showStartupNews) QruStartupNewsDialog(
   onContinue={dismissStartupNews(it)},
   onDetails={dismissStartupNews(it);tab=QruTab.NOVIDADES}
  )
  support?.let { kind ->
   AlertDialog(onDismissRequest={support=null},title={Text(if(kind=="help") "Como usar" else "Sobre o QRU")},
    text={Column(verticalArrangement=Arrangement.spacedBy(12.dp)){
     if(kind=="help"){
      Text("Pesquise uma palavra, artigo ou código. Toque no resultado para conferir a referência e abrir sua fonte.")
      Text("Use os atalhos de consultas frequentes para pesquisar infrações. Confira o enquadramento e as condições de autuação na fonte vigente.")
      Text("Na aba Normas, consulte os PDFs disponíveis na biblioteca offline. O acervo é parcial: a ausência de uma norma não indica revogação. Confira alterações e vigência antes de aplicar.")
     }else{
      Text("QRU? — QUAL A SITUAÇÃO. Consulta de referências de trânsito.")
      Text("Versão em desenvolvimento. As fichas e a análise guiada permanecem em conferência jurídica.")
      Text("O QRU não representa um órgão público. Consulte a fonte e a regra aplicável à data do fato.")
     }
    }},confirmButton={TextButton(onClick={support=null}){Text("ENTENDI")}})
  }
 }
}

@Composable private fun QruCentral(onSearch:(String)->Unit) {
 Column(Modifier.fillMaxSize().background(Color(0xFF081D32)).verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
  Text("CENTRAL QRU",style=MaterialTheme.typography.headlineMedium,color=Color(0xFFE1E9F1),fontWeight=FontWeight.Bold)
  Text("CONSULTAS TÉCNICAS",color=Color(0xFFB7C9D9))
  listOf(
   "Infrações e enquadramentos" to "infração",
   "Alcoolemia e recusa" to "165-A",
   "Habilitação e condutores" to "162",
   "Equipamentos obrigatórios" to "230",
   "Sinalização e circulação" to "208",
   "Motocicletas e ciclomotores" to "244",
   "Infrações relacionadas à remoção" to "remoção",
   "Placas e identificação veicular" to "placa"
  ).forEach { (title,query) ->
   Surface(onClick={onSearch(query)},shape=RoundedCornerShape(14.dp),color=Color(0xFF142D49),border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFF526D87)),modifier=Modifier.fillMaxWidth()) {
    Row(Modifier.padding(18.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)) {
     Icon(Icons.Default.ChevronRight,contentDescription=null,tint=Color(0xFFD5E0E9))
     Text(title,color=Color.White,fontWeight=FontWeight.SemiBold)
    }
   }
  }
  Text("Cada categoria abre uma pesquisa na base disponível; confira a norma vigente antes de aplicar.",color=Color(0xFFB7C9D9),style=MaterialTheme.typography.bodySmall)
 }
}

@Composable private fun SearchHome(initialQuery:String?=null,onMenu:()->Unit){
 val context=LocalContext.current
 val app=context.applicationContext as QruApplication
 val vm:SearchViewModel=viewModel(factory=SearchViewModelFactory(app.searchLegalContent))
 val state by vm.state.collectAsState()
 LaunchedEffect(initialQuery) { if(!initialQuery.isNullOrBlank()) { vm.query(initialQuery);vm.run() } }
 val keyboard=LocalSoftwareKeyboardController.current
 var selected by remember{mutableStateOf<SearchResult?>(null)}
 var guideReference by remember { mutableStateOf<String?>(null) }
 var guideExpanded by rememberSaveable { mutableStateOf(false) }
 fun voiceMessage(text:String){Toast.makeText(context,text,Toast.LENGTH_LONG).show()}
 val speech=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()){r->
  if(r.resultCode==Activity.RESULT_OK) r.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let{vm.query(it);vm.run()}
 }
 fun launchSpeech(){try{speech.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply{
  putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
  putExtra(RecognizerIntent.EXTRA_LANGUAGE,Locale.getDefault().toLanguageTag())
 })}catch(_:ActivityNotFoundException){voiceMessage("Pesquisa por voz indisponível neste celular. Use o teclado.")}catch(_:SecurityException){voiceMessage("Permita o microfone ou use o teclado.")}}
 val permission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){if(it)launchSpeech() else voiceMessage("Microfone não autorizado. Use o teclado.")}
 fun voice(){if(context.checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED)launchSpeech() else permission.launch(Manifest.permission.RECORD_AUDIO)}

 val quickOptions=listOf(
  "230, V" to "230, V","Art. 167" to "167","162, I" to "162, I",
  "Art. 252" to "252","165-A" to "165-A","230 XVIII" to "230 XVIII",
  "Art. 181" to "181","Art. 208" to "208","Art. 230" to "230",
  "Art. 244" to "244","Art. 168" to "168","Art. 195" to "195"
 )
 val quickPrefs=remember(context) { context.getSharedPreferences("qru_quick_access",android.content.Context.MODE_PRIVATE) }
 var quickKeys by remember {
  mutableStateOf((0..3).map { index ->
   quickPrefs.getString("slot_$index",null)?.takeIf { saved -> quickOptions.any { it.first==saved } }
    ?:quickOptions[index].first
  })
 }
 var editingQuick by rememberSaveable { mutableStateOf(false) }
 var editingSlot by rememberSaveable { mutableIntStateOf(-1) }
 fun selectQuick(slot:Int,label:String) {
  val updated=quickKeys.toMutableList()
  val other=updated.indexOf(label)
  if(other>=0 && other!=slot) updated[other]=updated[slot]
  updated[slot]=label
  quickKeys=updated
  quickPrefs.edit().apply {
   updated.forEachIndexed { index,value -> putString("slot_$index",value) }
  }.apply()
  editingSlot=-1
 }
 if(editingSlot>=0) AlertDialog(
  onDismissRequest={editingSlot=-1},
  title={Text("Escolher atalho")},
  text={Column(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())) {
   quickOptions.forEach { (label,_) ->
    TextButton(onClick={selectQuick(editingSlot,label)},modifier=Modifier.fillMaxWidth()) { Text(label) }
   }
  }},
  confirmButton={TextButton(onClick={editingSlot=-1}){Text("CANCELAR")}}
 )
 var expandedIncisos by rememberSaveable { mutableStateOf(listOf<String>()) }
 LazyColumn(Modifier.fillMaxSize().testTag("search_results"),contentPadding=PaddingValues(horizontal=16.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
  item(key="search_header") {
   Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp)) {
  Box(Modifier.fillMaxWidth().background(
   brush=Brush.linearGradient(listOf(Color(0xFF102541),Color(0xFF19446E),Color(0xFF102B49))),
   shape=RoundedCornerShape(24.dp)
  ).border(1.dp,Color(0xFF42688C),RoundedCornerShape(24.dp)).padding(vertical=18.dp,horizontal=10.dp)) {
  Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)) {
  QruWordmark()
  Text("QUAL A SITUAÇÃO",style=MaterialTheme.typography.labelLarge,color=MaterialTheme.colorScheme.secondary)
  }
   IconButton(onClick=onMenu,modifier=Modifier.align(Alignment.TopStart)){Icon(Icons.Default.Menu,"Abrir menu")}
  }
  OutlinedTextField(state.query,{vm.query(it)},Modifier.fillMaxWidth().testTag("search_query"),placeholder={Text("Artigo, código ou situação")},
   leadingIcon={IconButton(onClick={keyboard?.hide();vm.run()},enabled=state.query.isNotBlank()){Icon(Icons.Default.Search,"Executar consulta")}},
   trailingIcon={IconButton({voice()}){Icon(Icons.Default.Mic,"Pesquisa por voz")}},singleLine=true,
   keyboardOptions=KeyboardOptions(imeAction=ImeAction.Search),
   keyboardActions=KeyboardActions(onSearch={keyboard?.hide();vm.run()}))
  if(state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
  Text("CONSULTA OPERACIONAL  •  CATÁLOGO OFFLINE", style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.secondary)
   }
  }
  if(state.query.isBlank()) item(key="quick_access") {
   Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(12.dp)) {
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
     Text("ACESSO RÁPIDO",Modifier.weight(1f),style=MaterialTheme.typography.labelLarge,
      color=Color(0xFFC5D9EB),fontWeight=FontWeight.SemiBold)
     TextButton(onClick={editingQuick=!editingQuick}) {
      Icon(Icons.Default.Edit,null,Modifier.size(16.dp))
      Spacer(Modifier.width(4.dp))
      Text(if(editingQuick) "CONCLUIR" else "PERSONALIZAR")
     }
    }
    for(row in 0..1) {
     Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
      for(column in 0..1) {
       val slot=row*2+column
       val label=quickKeys[slot]
       val query=quickOptions.firstOrNull { it.first==label }?.second ?: label
       QruQuickAction(label,Icons.Default.Gavel,
        Modifier.weight(1f)) {
        if(editingQuick) editingSlot=slot else { vm.query(query);vm.run() }
       }
      }
     }
    }
    Text("CONSULTAS FREQUENTES",style=MaterialTheme.typography.labelSmall,color=Color(0xFFC5D9EB))
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
     listOf("165-A","230 XVIII","181").forEach { term ->
      SuggestionChip(onClick={vm.query(term);vm.run()},label={Text(term)})
     }
    }
    Text("Atalhos de pesquisa. Confira sempre a fonte oficial e a regra aplicável ao fato.",
     style=MaterialTheme.typography.bodySmall,color=Color(0xFFAABFD1))
   }
  }
  // Full-article queries are grouped into collapsible legal subdivisions.
  val articleNumber=state.query.trim().replace(Regex("^(?i)art(?:igo)?\\.?\\s*"),"")
      .takeIf { candidate -> candidate.matches(Regex("\\d+")) && state.results.any { it.article?.trim() == candidate } }
  if(articleNumber!=null && state.results.isNotEmpty()) {
   item(key="article_hierarchy_header") {
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(4.dp)) {
     Text("ART. $articleNumber • DESDOBRAMENTOS",color=Color(0xFFC5D9EB),
      style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
     Text("Os incisos começam recolhidos. Toque para consultar os enquadramentos.",
      style=MaterialTheme.typography.bodySmall)
     Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
      OutlinedButton(onClick={
       expandedIncisos=emptyList()
      }) { Text("RECOLHER TODOS") }
      TextButton(onClick={expandedIncisos=state.results.map { "$articleNumber:"+it.article.orEmpty().substringAfter(',',"").trim() }.distinct()}) { Text("EXPANDIR TODOS") }
     }
    }
   }
   val groups=state.results.groupBy { it.article.orEmpty().substringAfter(',',"").trim() }
   groups.forEach { (inciso,results) ->
    item(key="inciso:$articleNumber:$inciso") {
     val groupKey="$articleNumber:$inciso"
     val expanded=groupKey in expandedIncisos
     Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
      Surface(onClick={expandedIncisos=if(expanded) expandedIncisos-groupKey else expandedIncisos+groupKey},color=Color(0xFF142337),
       shape=RoundedCornerShape(14.dp),
       border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFF38536E))) {
       Row(Modifier.fillMaxWidth().padding(horizontal=14.dp,vertical=12.dp),
        verticalAlignment=Alignment.CenterVertically) {
        Text(if(inciso.isBlank()) "ARTIGO $articleNumber" else "INCISO $inciso",
         modifier=Modifier.weight(1f),fontWeight=FontWeight.SemiBold,color=Color(0xFFC1D4E6))
        Text("${results.size} ${if(results.size==1) "enquadramento" else "enquadramentos"}",style=MaterialTheme.typography.labelSmall)
        Spacer(Modifier.width(6.dp))
        Icon(if(expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
         contentDescription=if(expanded) "Recolher inciso" else "Expandir inciso")
       }
      }
      if(expanded) results.forEach { result ->
       ReferenceCard(result) { selected=result }
      }
     }
    }
   }
  } else {
   items(state.results,key={result -> "reference:"+result.stableKey},
    contentType={"reference"}) { result ->
    ReferenceCard(result) { selected=result }
   }
  }
  // Generic category names are not legal facts; guide users to specific references instead of inventing matches.
  if(!state.loading && state.results.isEmpty() &&
      CatalogSearch.normalize(state.query.trim()) in setOf("infracao","infracoes","multa","multas")) {
   item(key="generic_query_help") {
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(8.dp)) {
     Text("CONSULTA POR INFRAÇÃO",fontWeight=FontWeight.SemiBold,color=Color(0xFFC5D9EB))
     Text("Informe um artigo, código ou fato constatado. O termo genérico não identifica um enquadramento.")
     Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
      listOf("165-A","230, V","Art. 181").forEach { term ->
       SuggestionChip(onClick={vm.query(term);vm.run()},label={Text(term)})
      }
     }
    }
   }
  }
  if(state.query.isNotBlank() && state.message.isNotBlank() && state.message!="Faça uma consulta à base disponível.") {
   item(key="search_message") { Text(state.message,style=MaterialTheme.typography.bodySmall) }
  }
 }
 HabilitationGuideDialog(expanded=guideExpanded,onDismiss={guideExpanded=false},onReference={guideReference=it})
 guideReference?.let { code ->
  GuideReferenceLookup(code=code,search={ lookup -> app.searchLegalContent(lookup) },
   onSelected={ result -> guideReference=null; selected=result },onDismiss={guideReference=null})
 }
 selected?.let { current ->
  val index=state.results.indexOfFirst { it.stableKey==current.stableKey }
  ReferenceDialog(
   result=current,
   onDismiss={selected=null},
   onPrevious=if(index>0) ({ selected=state.results[index-1] }) else null,
   onNext=if(index>=0 && index<state.results.lastIndex) ({ selected=state.results[index+1] }) else null,
   position=if(index>=0) index+1 else null,
   total=if(index>=0) state.results.size else null
  )
 }
}

private fun openOfficialSource(context: android.content.Context, url: String) {
    val uri=Uri.parse(url)
    val host=uri.host?.lowercase(Locale.ROOT)
    val official=host?.endsWith(".gov.br")==true || host=="www2.camara.leg.br"
    if(uri.scheme!="https" || !official) return
    try { context.startActivity(Intent(Intent.ACTION_VIEW,uri)) }
    catch(_:ActivityNotFoundException) { Toast.makeText(context,"Não foi possível abrir a fonte.",Toast.LENGTH_LONG).show() }
}
@Composable private fun QruQuickAction(label:String,icon:androidx.compose.ui.graphics.vector.ImageVector,
 modifier:Modifier=Modifier,onClick:()->Unit) {
 Card(onClick=onClick,modifier=modifier.heightIn(min=84.dp),
  colors=CardDefaults.cardColors(containerColor=Color(0xFF142236)),
  border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFF38536E)),
  shape=RoundedCornerShape(18.dp)) {
  Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
   Icon(icon,contentDescription=null,tint=Color(0xFF82B8ED))
   Text(label,style=MaterialTheme.typography.labelLarge,color=Color(0xFFEDF3FA))
  }
 }
}

@Composable private fun ReferenceCard(result:SearchResult,onClick:()->Unit) {
    Card(onClick=onClick,modifier=Modifier.fillMaxWidth().testTag("reference_card")
        .border(1.dp,Color(0xFF38536E),RoundedCornerShape(18.dp)),
        shape=RoundedCornerShape(18.dp),
        colors=CardDefaults.cardColors(containerColor=Color(0xFF101A2A))) {
        Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(result.title,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold)
            Text("Art. ${result.article.orEmpty()}  •  ${result.code.orEmpty()}",
                color=Color(0xFFC1D4E6),style=MaterialTheme.typography.bodyMedium)
            Text(if (result.appliesUntil.isNotBlank()) "REFERÊNCIA COM DATA FINAL REGISTRADA • CONFERIR VIGÊNCIA" else "REFERÊNCIA EM CONFERÊNCIA",
                color=if (result.appliesUntil.isNotBlank()) Color(0xFFFFD18B) else Color(0xFFAABFD1),
                style=MaterialTheme.typography.labelSmall)
        }
    }
}
@Composable private fun QruExpandableSection(title:String,referenceKey:String,initiallyOpen:Boolean=false,content:@Composable ColumnScope.()->Unit) {
 var expanded by rememberSaveable(referenceKey,title) { mutableStateOf(initiallyOpen) }
 Surface(color=Color(0xFF142236),shape=RoundedCornerShape(16.dp),
  border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFF38536E))) {
  Column {
   Row(Modifier.fillMaxWidth().clickable { expanded=!expanded }.padding(14.dp),
    verticalAlignment=Alignment.CenterVertically) {
    Text(title,Modifier.weight(1f),style=MaterialTheme.typography.labelLarge,
     color=Color(0xFFD0E2F2),fontWeight=FontWeight.SemiBold)
    Icon(if(expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
     contentDescription=if(expanded) "Recolher" else "Expandir",tint=Color(0xFF82B8ED))
   }
   if(expanded) {
    HorizontalDivider(color=Color(0xFF38536E))
    Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp),content=content)
   }
  }
 }
}

@Composable private fun QruContentActions(copyText:String,shareText:String?=null) {
    val context=LocalContext.current
    val colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF233E68),contentColor=Color(0xFFEAF3FF))
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        Button(onClick={
            val clipboard=context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            if(clipboard!=null) {
                clipboard.setPrimaryClip(ClipData.newPlainText("QRU",copyText))
                Toast.makeText(context,"Copiado!",Toast.LENGTH_SHORT).show()
            }
        },modifier=Modifier.weight(1f).heightIn(min=48.dp),shape=RoundedCornerShape(14.dp),colors=colors,contentPadding=PaddingValues(horizontal=8.dp,vertical=8.dp)) {
            Icon(Icons.Default.ContentCopy,null,Modifier.size(18.dp),tint=Color(0xFF82B8ED))
            Spacer(Modifier.width(6.dp))
            Text("Copiar",style=MaterialTheme.typography.labelMedium)
        }
        if(shareText!=null) Button(onClick={
            val intent=Intent(Intent.ACTION_SEND).apply {
                type="text/plain"
                putExtra(Intent.EXTRA_TEXT,shareText)
            }
            try { context.startActivity(Intent.createChooser(intent,"Compartilhar QRU")) }
            catch (_: ActivityNotFoundException) { Toast.makeText(context,"Compartilhamento indisponível.",Toast.LENGTH_SHORT).show() }
        },modifier=Modifier.weight(1.5f).heightIn(min=48.dp),shape=RoundedCornerShape(14.dp),colors=colors,contentPadding=PaddingValues(horizontal=8.dp,vertical=8.dp)) {
            Icon(Icons.Default.Share,null,Modifier.size(18.dp),tint=Color(0xFF82B8ED))
            Spacer(Modifier.width(6.dp))
            Text("Compartilhar",style=MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable private fun ReferenceDialog(result:SearchResult,onDismiss:()->Unit,onPrevious:(()->Unit)?=null,onNext:(()->Unit)?=null,position:Int?=null,total:Int?=null) {
    val referenceScrollState = rememberScrollState()
    var alternativeCode by remember(result.stableKey) { mutableStateOf<String?>(null) }
    var alternativeResult by remember(result.stableKey) { mutableStateOf<SearchResult?>(null) }
    val navigationContext = LocalContext.current
    LaunchedEffect(alternativeCode) {
        val code = alternativeCode ?: return@LaunchedEffect
        val navigationApp = navigationContext.applicationContext as QruApplication
        val matches = navigationApp.searchLegalContent(code).filter { it.code == code }
        val activeMatches = matches.filter { navigationApp.legalRepository.isActiveReference(it) }
        alternativeCode = null
        if (activeMatches.size == 1) {
            alternativeResult = activeMatches.single()
        } else {
            Toast.makeText(navigationContext,"Enquadramento indisponível ou ambíguo no catálogo local.",Toast.LENGTH_LONG).show()
        }
    }
    alternativeResult?.let { target ->
        androidx.compose.runtime.key(target.stableKey) {
            ReferenceDialog(result=target,onDismiss={alternativeResult=null})
        }
        return
    }

    val context=LocalContext.current
    var documents by remember { mutableStateOf<List<OfflinePdfDocument>>(emptyList()) }
    var ranges by remember { mutableStateOf<List<ReferencePageRange>>(emptyList()) }
    var referenceLoading by remember { mutableStateOf(true) }
    var offlineOpened by rememberSaveable(result.stableKey) { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val loaded=withContext(Dispatchers.IO) {
            val docs=runCatching {
                context.assets.open("norms/pdf-catalog.json").bufferedReader().use {
                    Gson().fromJson(it,Array<OfflinePdfDocument>::class.java).toList()
                }
            }.getOrDefault(emptyList())
            val pages=runCatching {
                context.assets.open("norms/reference-page-ranges.json").bufferedReader().use {
                    Gson().fromJson(it,Array<ReferencePageRange>::class.java).toList()
                }
            }.getOrDefault(emptyList())
            docs to pages
        }
        documents=loaded.first;ranges=loaded.second;referenceLoading=false
    }
    val offline=result.source?.let { resolveOfflineReference(documents,ranges,it,result.code) }
    // Editorial package starts empty. Never infer approval from a bundled PDF or search result.
    var approvedOperationalFiche by remember(result.stableKey) { mutableStateOf<OperationalReference?>(null) }
    LaunchedEffect(result.stableKey) {
        approvedOperationalFiche = withContext(Dispatchers.IO) {
            runCatching {
                val json = context.assets.open("operational/approved-fiches.json")
                    .bufferedReader().use { it.readText() }
                // Recheck the selected result against the active catalog before publication.
                val code = result.code ?: return@runCatching null
                val expectedDigest = context.assets.open("operational/approved-fiches.sha256")
                    .bufferedReader().use { it.readText().trim() }
                val app = context.applicationContext as QruApplication
                if (!app.legalRepository.isActiveReference(result)) return@runCatching null
                OperationalFichePackage.approvedByCodeWithDigest(json, setOf(code), expectedDigest)[code]
            }.getOrNull()
        }
    }
    AlertDialog(onDismissRequest=onDismiss,containerColor=Color(0xFF101A2A),shape=RoundedCornerShape(24.dp),title={Text(result.title,fontWeight=FontWeight.SemiBold)},text={
        Column(Modifier.verticalScroll(referenceScrollState),verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Text("Art. ${result.article.orEmpty()}  •  código ${result.code.orEmpty()}",color=Color(0xFFC1D4E6),style=MaterialTheme.typography.labelLarge)

            when (val entry = br.com.qru.transito.domain.model.VerifiedTrafficFines.catalog.lookup(result.code)) {
                is br.com.qru.transito.domain.model.TrafficFineEntry.Fixed -> {
                    val currency = java.text.NumberFormat.getCurrencyInstance(java.util.Locale("pt", "BR"))
                    fun formatCents(cents: Long) = currency.format(java.math.BigDecimal.valueOf(cents, 2))
                    Text("Valor da multa: " + formatCents(entry.fine.amountCents), fontWeight=FontWeight.SemiBold)
                    Text(entry.fine.legalBasis, style=MaterialTheme.typography.bodySmall)
                    entry.fine.recurrenceAmountCents?.let { amount ->
                        Text("Reincidência: " + formatCents(amount), fontWeight=FontWeight.SemiBold)
                        Text(entry.fine.recurrenceCondition.orEmpty(), style=MaterialTheme.typography.bodySmall)
                    }
                }
                is br.com.qru.transito.domain.model.TrafficFineEntry.Special -> {
                    Text("Multa com cálculo especial", fontWeight=FontWeight.SemiBold)
                    Text(entry.calculationRule)
                    Text(entry.legalBasis, style=MaterialTheme.typography.bodySmall)
                }
                br.com.qru.transito.domain.model.TrafficFineEntry.Pending ->
                    Text("Valor da multa: em conferência", style=MaterialTheme.typography.bodySmall)
            }


            if(position!=null && total!=null && total>1) {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
                    TextButton(onClick={onPrevious?.invoke()},enabled=onPrevious!=null) { Text("ANTERIOR") }
                    Text("$position de $total",style=MaterialTheme.typography.labelSmall,color=Color(0xFFC1D4E6))
                    TextButton(onClick={onNext?.invoke()},enabled=onNext!=null) { Text("PRÓXIMA") }
                }
            }
            if (result.appliesFrom.isBlank() && result.appliesUntil.isBlank()) {
                Text("VIGÊNCIA NÃO VALIDADA NO CATÁLOGO", color=Color(0xFFFFD18B), fontWeight=FontWeight.SemiBold)
                Text("A ausência de datas cadastradas não confirma vigência. Consulte a norma oficial aplicável à data do fato.", style=MaterialTheme.typography.bodySmall)
            }
            if (result.appliesUntil.isNotBlank()) {
                Text("ATENÇÃO À DATA FINAL REGISTRADA", color=Color(0xFFFFD18B), fontWeight=FontWeight.SemiBold)
                Text("O catálogo registra término em ${result.appliesUntil}. Confira a norma oficial e a data do fato antes de utilizar esta referência.", style=MaterialTheme.typography.bodySmall)
            }
            if (result.code == "757-90") {
                Text("REFERÊNCIA HISTÓRICA • MBFT 2022", color=Color(0xFFFFD18B), fontWeight=FontWeight.SemiBold)
                Text("Esta referência está vinculada ao MBFT original de 2022. Antes de utilizar o enquadramento, confira a ficha vigente e as alterações aplicáveis, inclusive as da Resolução CONTRAN nº 1.031/2026.", style=MaterialTheme.typography.bodySmall)
            }
            if (approvedOperationalFiche == null) {
                Text("REFERÊNCIA EM CONFERÊNCIA • validação jurídica pendente",color=Color(0xFFB6C8D8),style=MaterialTheme.typography.labelSmall)
                Text("As seções abaixo não constituem orientação de autuação enquanto não houver aprovação editorial.",style=MaterialTheme.typography.bodySmall)
            } else {
                Text("ORIENTAÇÃO OPERACIONAL APROVADA • confira a vigência e as fontes",color=Color(0xFFBCE7D0),style=MaterialTheme.typography.labelSmall)
            }
            if (!referenceLoading && offline == null) {
                result.source?.let { source ->
                    OutlinedButton(onClick={openOfficialSource(context,source)},modifier=Modifier.fillMaxWidth()) {
                        Text("CONSULTAR FONTE OFICIAL")
                    }
                }
            }
            // One fiche for all experience levels: a short, always-visible orientation first.
            // Detailed legal and operational sections remain expandable below.
            Text("CONSULTA RÁPIDA",fontWeight=FontWeight.SemiBold,color=Color(0xFFC1D4E6),style=MaterialTheme.typography.labelLarge)
            Text(result.title,style=MaterialTheme.typography.bodyMedium)
            Text(if (approvedOperationalFiche == null) "Consulte a ficha oficial para verificar os requisitos desta infração." else "Abra os tópicos para conferir requisitos, exceções, medidas e fundamentos.",style=MaterialTheme.typography.bodySmall)
            QruExpandableSection("QUANDO AUTUAR",referenceKey=result.stableKey,initiallyOpen=false) {
            if (approvedOperationalFiche == null) Text("Orientação operacional ainda não aprovada. Consulte a ficha oficial antes de decidir.")
            else approvedOperationalFiche?.whenApplicable?.forEach { item ->
                Text(item.text)
                item.evidence.forEach { source ->
                    TextButton(onClick={ openOfficialSource(context, source.url) }) {
                        Text("Fonte oficial: ${source.locator}", style=MaterialTheme.typography.bodySmall)
                    }
                }
                if(item.evidence.isNotEmpty()) {
                    val shareText=buildString {
                        append("QRU TRÂNSITO\nQUANDO AUTUAR\n")
                        append("Art. "+result.article.orEmpty()+" • código "+result.code.orEmpty()+"\n")
                        append(item.text)
                        item.evidence.forEach { source -> append("\nFonte oficial: "+source.locator+" — "+source.url) }
                        append("\nConfira a vigência e a norma aplicável à data do fato.")
                    }
                    QruContentActions(copyText=shareText,shareText=shareText)
                }
            }
            }
            QruExpandableSection("QUANDO NÃO AUTUAR",referenceKey=result.stableKey) {
            if (approvedOperationalFiche == null) Text("Hipóteses de não enquadramento pendentes de revisão jurídica. A ausência de requisitos deste artigo não significa necessariamente outra infração.")
            else approvedOperationalFiche?.exceptions?.forEach { item ->
                val codes = item.alternativeCodes.orEmpty()
                val linkedText = androidx.compose.ui.text.buildAnnotatedString {
                    append(item.text)
                    codes.forEach { code ->
                        append(" ")
                        pushStringAnnotation(tag="enquadramento", annotation=code)
                        pushStyle(androidx.compose.ui.text.SpanStyle(
                            color=Color(0xFF82B8ED),
                            textDecoration=androidx.compose.ui.text.style.TextDecoration.Underline))
                        append(code)
                        pop()
                        pop()
                    }
                }
                androidx.compose.foundation.text.ClickableText(
                    text=linkedText,
                    style=MaterialTheme.typography.bodyMedium.copy(color=MaterialTheme.colorScheme.onSurface),
                    onClick={ offset ->
                        linkedText.getStringAnnotations("enquadramento",offset,offset)
                            .firstOrNull()?.let { alternativeCode=it.item }
                    }
                )
                item.evidence.forEach { source ->
                    TextButton(onClick={ openOfficialSource(context, source.url) }) {
                        Text("Fonte oficial: ${source.locator}", style=MaterialTheme.typography.bodySmall)
                    }
                }
                if(item.evidence.isNotEmpty()) {
                    val shareText=buildString {
                        append("QRU TRÂNSITO\nQUANDO NÃO AUTUAR\n")
                        append("Art. "+result.article.orEmpty()+" • código "+result.code.orEmpty()+"\n")
                        append(item.text)
                        if(codes.isNotEmpty()) append("\nEnquadramentos alternativos: "+codes.joinToString(", "))
                        item.evidence.forEach { source -> append("\nFonte oficial: "+source.locator+" — "+source.url) }
                        append("\nConfira a vigência e a norma aplicável à data do fato.")
                    }
                    QruContentActions(copyText=shareText,shareText=shareText)
                }
            }
            }
            QruExpandableSection("EXEMPLOS DE OBSERVAÇÃO NO AIT",referenceKey=result.stableKey) {
                Text("Utilize somente os dados efetivamente constatados. Adapte o modelo ao caso concreto; não registre fatos presumidos.",style=MaterialTheme.typography.bodySmall)
                val examples=approvedOperationalFiche?.observations.orEmpty()
                if(examples.isEmpty()) {
                    Text("Exemplos específicos deste enquadramento aguardam revisão e aprovação editorial. Consulte o MBFT e a norma vigente antes de preencher o AIT.")
                } else {
                    examples.forEachIndexed { index,item ->
                        Text("EXEMPLO ${index+1}",fontWeight=FontWeight.SemiBold,color=Color(0xFFC1D4E6))
                        Text(item.text)
                        QruContentActions(copyText=item.text)
                        item.evidence.forEach { source ->
                            TextButton(onClick={openOfficialSource(context,source.url)}) {
                                Text("Fundamento: ${source.locator}",style=MaterialTheme.typography.bodySmall)
                            }
                        }
                        HorizontalDivider(color=Color(0xFF38536E))
                    }
                }
            }
            QruExpandableSection("ENQUADRAMENTOS RELACIONADOS",referenceKey=result.stableKey) {
            Text("Nenhuma combinação ou enquadramento alternativo é sugerido automaticamente.",fontWeight=FontWeight.SemiBold)
            Text("Para comparar referências, utilize a busca do QRU e abra cada ficha individual. Verifique os elementos de cada infração, a responsabilidade e a regra aplicável à data do fato.",style=MaterialTheme.typography.bodySmall)
            Text("A coexistência de artigos em uma pesquisa não comprova concurso de infrações nem autoriza autuação cumulativa.",style=MaterialTheme.typography.bodySmall)
            HorizontalDivider(color=Color(0xFF38536E))
            Text("ANÁLISE DE ALTERNATIVAS",fontWeight=FontWeight.SemiBold,color=Color(0xFFC1D4E6))
            Text("Se os requisitos deste enquadramento não estiverem presentes, examine outras hipóteses somente quando os fatos constatados e a legislação vigente as sustentarem.",style=MaterialTheme.typography.bodySmall)
            Text("INFRAÇÃO NÃO CARACTERIZADA COM OS DADOS DISPONÍVEIS",fontWeight=FontWeight.SemiBold,color=Color(0xFFC1D4E6))
            Text("Quando não houver elementos suficientes para caracterizar uma infração, não presuma outra apenas para gerar uma autuação. A ausência de comprovação não equivale a uma conclusão definitiva sobre todos os fatos.",style=MaterialTheme.typography.bodySmall)
            HorizontalDivider(color=Color(0xFF38536E))
            Text("CHECKLIST PARA CONFERÊNCIA",fontWeight=FontWeight.SemiBold,color=Color(0xFFC1D4E6))
            Text("1. Qual fato foi diretamente constatado? Registre apenas os elementos observáveis.",style=MaterialTheme.typography.bodySmall)
            Text("2. Todos os requisitos do enquadramento consultado estão presentes? Confira a ficha oficial vigente.",style=MaterialTheme.typography.bodySmall)
            Text("3. Existe alguma condição, exceção ou regra especial aplicável ao veículo, condutor ou circunstância?",style=MaterialTheme.typography.bodySmall)
            Text("4. Se cogitar outro artigo, confira separadamente seus requisitos e medidas administrativas antes de decidir.",style=MaterialTheme.typography.bodySmall)
            Text("Sugestões automáticas baseadas em narrativa ainda não estão disponíveis nem validadas.",style=MaterialTheme.typography.labelSmall)
            }
            QruExpandableSection("MEDIDAS ADMINISTRATIVAS",referenceKey=result.stableKey) {
            if (approvedOperationalFiche == null) Text("Retenção, remoção e regularização dependem da norma aplicável e de conferência editorial.")
            else approvedOperationalFiche?.measures?.forEach { item ->
                Text("MODALIDADE: " + when(item.kind.name) {
                    "RETENTION" -> "RETENÇÃO"
                    "REMOVAL" -> "REMOÇÃO"
                    else -> "SEM MEDIDA PREVISTA NA FICHA"
                },fontWeight=FontWeight.SemiBold,color=Color(0xFFC1D4E6))
                Text(item.rule.text)
                item.rule.evidence.forEach { source ->
                    TextButton(onClick={ openOfficialSource(context, source.url) }) {
                        Text("Fonte oficial: ${source.locator}", style=MaterialTheme.typography.bodySmall)
                    }
                }
                item.conditions.forEach { condition ->
                    Text("CONDIÇÃO: ${condition.text}",style=MaterialTheme.typography.bodySmall)
                    condition.evidence.forEach { source ->
                        TextButton(onClick={openOfficialSource(context,source.url)}) {
                            Text("Fundamento da condição: ${source.locator}",style=MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item.deadline?.let { deadline ->
                    Text("PRAZO MÁXIMO REGISTRADO: ${deadline.maximumDays} dias",style=MaterialTheme.typography.bodySmall)
                    Text(deadline.legalBasis.text,style=MaterialTheme.typography.bodySmall)
                    deadline.legalBasis.evidence.forEach { source ->
                        TextButton(onClick={openOfficialSource(context,source.url)}) {
                            Text("Fundamento do prazo: ${source.locator}",style=MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item.systemDependency?.let { dependency ->
                    Text("DEPENDÊNCIA OPERACIONAL: $dependency",style=MaterialTheme.typography.bodySmall)
                }
                HorizontalDivider(color=Color(0xFF38536E))
            }
            }
            Text(result.reviewStatus,style=MaterialTheme.typography.bodySmall)
            if(result.appliesFrom.isNotBlank()) Text("Início registrado no catálogo: ${result.appliesFrom}")
            if(result.appliesUntil.isNotBlank()) Text("Fim registrado no catálogo: ${result.appliesUntil}")
            Text("Confira a fonte oficial e a regra aplicável à data do fato.")
            if(offline!=null) {
                Text("Ficha individual da publicação original • ${offline.range.last-offline.range.first+1} páginas. Confira também alterações posteriores.",style=MaterialTheme.typography.bodySmall)
            } else if(!referenceLoading) Text("Ficha individual ainda indisponível nesta versão. A opção abaixo abre a fonte completa.",style=MaterialTheme.typography.bodySmall)
        }
    },confirmButton={
        if(referenceLoading) TextButton(onClick={},enabled=false){Text("CARREGANDO")}
        else if(offline!=null) TextButton(onClick={offlineOpened=true}) { Text("ABRIR FICHA") }
        else result.source?.let{source->TextButton(onClick={openOfficialSource(context,source)}){Text("ABRIR FONTE OFICIAL")}}
      },dismissButton={TextButton(onClick=onDismiss){Text("VOLTAR")}})
    if(offlineOpened && offline!=null) {
        val doc=offline.document
        OfflinePdfReader(doc.sha256,doc.file,"Ficha ${result.code} • art. ${result.article}",doc.pageCount,initialPage=offline.range.first,pageRange=offline.range) { offlineOpened=false }
    }
}
@Composable private fun CatalogPage(tab:QruTab) {
    val context=LocalContext.current
    val app=context.applicationContext as QruApplication
    if(tab==QruTab.SITUACOES) { SituationsPage();return }
    Column(Modifier.fillMaxSize().verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Text(tab.label,style=MaterialTheme.typography.headlineLarge,color=MaterialTheme.colorScheme.secondary,fontWeight=FontWeight.Bold)
        when(tab) {
            QruTab.CTB -> {
                CtbOfflineContents { url -> openOfficialSource(context,url) }

            }
            QruTab.NORMAS -> {
                Text("Biblioteca de normas",style=MaterialTheme.typography.titleLarge)
                OfflineNormLibrary()
                Text("Acervo offline em expansão. Os documentos disponíveis nesta versão são abertos pela Biblioteca. Publicações originais: confira alterações e vigência antes de aplicar a norma.",style=MaterialTheme.typography.bodySmall)
            }
            QruTab.NOVIDADES -> {
                QruLatestNewsCard()
                Text("Recursos desta versão",style=MaterialTheme.typography.titleLarge)
                Text("Catálogo • ${app.bundledCatalog.all().size} referências disponíveis para busca sem internet.")
                Text("Busca por artigo, código e termos práticos. Links para conferir as fontes oficiais.")
                Text("Validação final das fichas: pendente.")
                Text("As atualizações de conteúdo são recebidas pelo servidor e verificadas por assinatura. A disponibilidade depende da publicação de um pacote.")
            }
            else -> Unit
        }
    }
}


@Composable private fun SituationsPage() {
 var offlineRefresh by remember { mutableIntStateOf(0) }
 val context=LocalContext.current
 val studioVideos=remember(context) {
  runCatching {
   context.assets.open("studio/videos.json").bufferedReader().use { reader ->
    QruVideoCatalog.published(reader.readText())
   }
  }.getOrDefault(emptyList())
 }
 val app=context.applicationContext as QruApplication
 val vm:SearchViewModel=viewModel(key="situations_search",factory=SearchViewModelFactory(app.searchLegalContent))
 val state by vm.state.collectAsState()
 var selected by remember { mutableStateOf<SearchResult?>(null) }
 LazyColumn(Modifier.fillMaxSize().testTag("situations_results"),
  contentPadding=PaddingValues(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
  item(key="situations_header") {
   Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(14.dp)) {
    Text("Situações",style=MaterialTheme.typography.headlineLarge,color=MaterialTheme.colorScheme.secondary,fontWeight=FontWeight.Bold)
    Text("Encontre a referência legal antes de assistir à explicação.",
     style=MaterialTheme.typography.bodyMedium)
    Text("CONSULTAS RÁPIDAS",style=MaterialTheme.typography.labelMedium,
     color=MaterialTheme.colorScheme.secondary)
    val popularSituations=listOf(
     "bafômetro","recusa","CNH vencida","licenciamento","pneu","retrovisor"
    )
    popularSituations.chunked(2).forEach { pair ->
     Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
      pair.forEach { term ->
       OutlinedButton(onClick={vm.query(term);vm.run()},
        modifier=Modifier.weight(1f).testTag("situation_"+term),
        contentPadding=PaddingValues(horizontal=8.dp,vertical=10.dp)) {
        Text(term,maxLines=1,style=MaterialTheme.typography.labelMedium)
       }
      }
     }
    }
    Card(Modifier.fillMaxWidth()) {
     Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
      Row(verticalAlignment=Alignment.CenterVertically,
       horizontalArrangement=Arrangement.spacedBy(8.dp)) {
       Icon(Icons.Default.OndemandVideo,contentDescription=null,
        tint=MaterialTheme.colorScheme.secondary)
       Text("QRU Studio",style=MaterialTheme.typography.titleMedium,
        fontWeight=FontWeight.Bold)
      }
      Text("Vídeos operacionais em preparação.",
       style=MaterialTheme.typography.bodyMedium)
      Text("Os episódios serão publicados somente após revisão jurídica. " +
       "A biblioteca terá acesso às fichas e suporte a vídeos offline.",
       style=MaterialTheme.typography.bodySmall)
     }
    }
    if(state.query.isNotBlank()) Text("Referências para: ${state.query}")
    if(state.loading) LinearProgressIndicator(Modifier.fillMaxWidth().testTag("situations_loading"))
   }
  }
  if(studioVideos.isNotEmpty()) {
   item(key="studio_video_heading") {
    Text("VÍDEOS REVISADOS",style=MaterialTheme.typography.titleMedium,
     color=MaterialTheme.colorScheme.secondary)
   }
   items(studioVideos,key={ "studio:"+it.id },contentType={ "video" }) { video ->
    Card(Modifier.fillMaxWidth()) {
     Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
      Text(video.title,style=MaterialTheme.typography.titleMedium)
      Text(video.description,style=MaterialTheme.typography.bodyMedium)
      Text("Referência: ${video.legalReference}",style=MaterialTheme.typography.bodySmall)
      val localFile=java.io.File(
       context.getExternalFilesDir(android.os.Environment.DIRECTORY_MOVIES),
       "qru-studio-"+video.id+".mp4")
      var offlineAvailable by remember(video.id,video.sha256) { mutableStateOf(false) }
      var downloadRequested by remember(video.id) { mutableStateOf(false) }
      val downloadPreferences=remember(context) {
       context.getSharedPreferences("qru_studio_downloads",Context.MODE_PRIVATE)
      }
      var downloadId by remember(video.id) {
       mutableStateOf(downloadPreferences.getLong(video.id,-1L).takeIf { it>0L })
      }
      var videoRefresh by remember(video.id) { mutableIntStateOf(0) }
      var downloadActive by remember(video.id) { mutableStateOf(downloadId != null) }
      LaunchedEffect(video.id,downloadId,videoRefresh) {
       downloadActive=withContext(Dispatchers.IO) {
        val id=downloadId ?: return@withContext false
        runCatching {
         val manager=context.getSystemService(Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
         manager.query(android.app.DownloadManager.Query().setFilterById(id))?.use { cursor ->
          if(!cursor.moveToFirst()) false else {
           val index=cursor.getColumnIndex(android.app.DownloadManager.COLUMN_STATUS)
           val status=if(index>=0) cursor.getInt(index) else -1
           status==android.app.DownloadManager.STATUS_PENDING ||
            status==android.app.DownloadManager.STATUS_RUNNING ||
            status==android.app.DownloadManager.STATUS_PAUSED
          }
         } ?: true // Unknown query result: do not enqueue a duplicate.
        }.getOrDefault(true) // Fail closed until the status can be checked.
       }
       downloadRequested=downloadActive
      }
      DisposableEffect(context,video.id) {
       val receiver=object : android.content.BroadcastReceiver() {
        override fun onReceive(receiverContext: Context?, intent: Intent?) {
         if(intent?.action==android.app.DownloadManager.ACTION_DOWNLOAD_COMPLETE &&
          intent.getLongExtra(android.app.DownloadManager.EXTRA_DOWNLOAD_ID,-1L)==downloadId) {
          videoRefresh++
         }
        }
       }
       val filter=android.content.IntentFilter(
        android.app.DownloadManager.ACTION_DOWNLOAD_COMPLETE)
       androidx.core.content.ContextCompat.registerReceiver(
        context,receiver,filter,androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED)
       onDispose { runCatching { context.unregisterReceiver(receiver) } }
      }
      var checkingOffline by remember(video.id,video.sha256) { mutableStateOf(true) }
      LaunchedEffect(video.id,video.sha256,videoRefresh) {
       checkingOffline=true
       offlineAvailable=withContext(Dispatchers.IO) {
        QruStudioIntegrity.matches(localFile,video.sha256)
       }
       checkingOffline=false
      }
      if(checkingOffline) {
       Text("Verificando vídeo offline...",style=MaterialTheme.typography.bodySmall)
      }
      if(!checkingOffline && localFile.isFile && !offlineAvailable) {
       Text("Arquivo offline não validado. Exclua e baixe novamente.",
        style=MaterialTheme.typography.bodySmall)
       TextButton(onClick={
        runCatching { localFile.delete() }.onSuccess { deleted ->
         if(deleted) {
          videoRefresh++
          Toast.makeText(context,"Arquivo inválido excluído.",Toast.LENGTH_SHORT).show()
         } else {
          Toast.makeText(context,"Não foi possível excluir o arquivo.",Toast.LENGTH_SHORT).show()
         }
        }.onFailure {
         Toast.makeText(context,"Não foi possível excluir o arquivo.",Toast.LENGTH_SHORT).show()
        }
       }) { Icon(Icons.Default.DeleteOutline,contentDescription=null);Text("EXCLUIR ARQUIVO INVÁLIDO") }
      }
      if(downloadRequested && !offlineAvailable) {
       Text("Download solicitado. Verifique as notificações e atualize a conferência após a conclusão.",
        style=MaterialTheme.typography.bodySmall)
      }
      TextButton(onClick={videoRefresh++}) {
       Icon(Icons.Default.Refresh,contentDescription=null)
       Text("VERIFICAR DOWNLOADS")
      }
      if(!checkingOffline && offlineAvailable) {
       Text("Arquivo local disponível",style=MaterialTheme.typography.labelSmall,
        color=MaterialTheme.colorScheme.secondary)
       TextButton(onClick={
        runCatching {
         if(localFile.delete()) {
          videoRefresh++
          Toast.makeText(context,"Vídeo offline excluído.",Toast.LENGTH_SHORT).show()
         } else {
          Toast.makeText(context,"Não foi possível excluir o vídeo.",Toast.LENGTH_SHORT).show()
         }
        }.onFailure {
         Toast.makeText(context,"Não foi possível excluir o vídeo.",Toast.LENGTH_SHORT).show()
        }
       }) { Icon(Icons.Default.DeleteOutline,contentDescription=null);Text("EXCLUIR ARQUIVO") }
       TextButton(onClick={
        runCatching {
         val uri=androidx.core.content.FileProvider.getUriForFile(
          context,context.packageName+".files",localFile)
         val intent=Intent(Intent.ACTION_VIEW).apply {
          setDataAndType(uri,"video/mp4")
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
         }
         context.startActivity(intent)
        }.onFailure {
         Toast.makeText(context,"Não foi possível reproduzir o arquivo local.",
          Toast.LENGTH_LONG).show()
        }
       }) { Icon(Icons.Default.PlayCircle,contentDescription=null);Text("ASSISTIR OFFLINE") }
      }
      Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
       TextButton(onClick={
        val intent=Intent(Intent.ACTION_VIEW,Uri.parse(video.videoUrl))
        runCatching { context.startActivity(intent) }
         .onFailure { Toast.makeText(context,"Não foi possível abrir o vídeo.",Toast.LENGTH_SHORT).show() }
       }) { Icon(Icons.Default.PlayArrow,contentDescription=null);Text("ASSISTIR") }
       if(video.youtubeUrl != null) {
        TextButton(onClick={
         val intent=Intent(Intent.ACTION_VIEW,Uri.parse(video.youtubeUrl))
         runCatching { context.startActivity(intent) }
          .onFailure { Toast.makeText(context,"Não foi possível abrir o YouTube.",Toast.LENGTH_SHORT).show() }
        }) { Text("YOUTUBE") }
       }
       TextButton(enabled=!offlineAvailable && !downloadActive && !downloadRequested && !checkingOffline,onClick={
        val request=android.app.DownloadManager.Request(Uri.parse(video.videoUrl))
         .setTitle(video.title)
         .setDescription("Vídeo QRU Studio para consulta offline")
         .setNotificationVisibility(
          android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
         .setDestinationInExternalFilesDir(
          context,android.os.Environment.DIRECTORY_MOVIES,"qru-studio-"+video.id+".mp4")
        runCatching {
         val manager=context.getSystemService(Context.DOWNLOAD_SERVICE)
          as android.app.DownloadManager
         manager.enqueue(request)
        }.onSuccess { queuedId ->
         downloadId=queuedId
         downloadPreferences.edit().putLong(video.id,queuedId).apply()
         downloadRequested=true
         downloadActive=true
         Toast.makeText(context,"Download iniciado. Acompanhe nas notificações.",
          Toast.LENGTH_LONG).show()
        }.onFailure {
         Toast.makeText(context,"Não foi possível iniciar o download.",
          Toast.LENGTH_LONG).show()
        }
       }) { Icon(Icons.Default.Download,contentDescription=null);Text("BAIXAR") }
      }
     }
    }
   }
  }
  items(state.results,key={ "situation:"+it.stableKey },contentType={ "reference" }) { result ->
   ReferenceCard(result) { selected=result }
  }
  item(key="situations_footer") {
   Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
    if(state.query.isNotBlank() && !state.loading && state.results.isEmpty()) {
     Text(state.message,style=MaterialTheme.typography.bodySmall)
     TextButton(onClick={vm.run()}) { Text("TENTAR NOVAMENTE") }
    }

   }
  }
 }
 selected?.let { ReferenceDialog(it,onDismiss={selected=null}) }
}

@Composable private fun CtbSectionCard(title:String,description:String,onClick:()->Unit) {
 Card(onClick=onClick,modifier=Modifier.fillMaxWidth()) {
  Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
   Row(Modifier.fillMaxWidth()) {
    Text(title,style=MaterialTheme.typography.titleMedium,color=MaterialTheme.colorScheme.secondary,modifier=Modifier.weight(1f))
    Icon(Icons.Default.ChevronRight,"Abrir fonte oficial online")
   }
   Text(description,style=MaterialTheme.typography.bodyMedium)
   Text("Fonte oficial • requer internet",style=MaterialTheme.typography.labelSmall)
  }
 }
}

@Composable private fun QruWordmark(compact:Boolean=false) {
 Image(
  painter=painterResource(R.drawable.qru_wordmark),
  // Preserve the existing metallic highlights while removing the legacy purple hue.
  colorFilter=ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }),
  contentDescription="QRU?",
  contentScale=ContentScale.Fit,
  modifier=Modifier.width(if(compact) 144.dp else 180.dp).height(if(compact) 48.dp else 64.dp)
 )
}
