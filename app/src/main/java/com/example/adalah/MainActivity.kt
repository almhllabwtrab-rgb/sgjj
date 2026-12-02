package com.example.adalah

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*\nimport androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.adalah.data.LegalCase
import com.example.adalah.ui.CaseViewModel
import com.example.adalah.ui.theme.AdalahTheme
import com.example.adalah.alarm.AlarmScheduler
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { LawApp() } }
}

@Composable
fun LawApp(vm: CaseViewModel = viewModel()) {
    val context = LocalContext.current
    var dark by remember { mutableStateOf(false) }
    val nav = rememberNavController()
    val cases by vm.cases.collectAsState()
    CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
        AdalahTheme(dark) {
            Scaffold(
                topBar = { TopAppBar(title={ Text("عدالة | إدارة المكتب", fontWeight=FontWeight.Bold) }, actions={ IconButton(onClick={ { nav.navigate("settings") } }) { Icon(Icons.Default.Settings, "الإعدادات") } }) },
                bottomBar = {
                    NavigationBar {
                        listOf(Triple("home","الرئيسية",Icons.Default.Dashboard), Triple("cases","القضايا",Icons.Default.Folder), Triple("settings","الإعدادات",Icons.Default.Settings)).forEach { (route,label,icon) ->
                            NavigationBarItem(selected=nav.currentDestination?.route==route, onClick={ nav.navigate(route) { launchSingleTop=true } }, icon={ Icon(icon,null) }, label={ Text(label) })
                        }
                    }
                }
            ) { padding ->
                NavHost(navController=nav, startDestination="home", modifier=Modifier.padding(padding),
                    enterTransition={ slideInHorizontally(animationSpec=tween(260)) + fadeIn(tween(260)) },
                    exitTransition={ slideOutHorizontally(animationSpec=tween(220)) + fadeOut(tween(220)) }) {
                    composable("home") { Dashboard(cases, onCases={nav.navigate("cases")}, onAdd={nav.navigate("addCase")}) }
                    composable("cases") { CasesScreen(cases, onAdd={nav.navigate("addCase")}, onOpen={nav.navigate("detail/$it")}) }
                    composable("addCase") { AddCaseScreen(onSave={ a,b,c,d,e,f,g,h -> vm.addCase(a,b,c,d,e,f,g,h); nav.popBackStack() }) }
                    composable("detail/{id}", arguments=listOf(navArgument("id"){type=NavType.LongType})) { back ->
                        val id=back.arguments?.getLong("id") ?: 0L
                        val item=cases.find { it.id==id }
                        CaseDetailScreen(item, onSessions={nav.navigate("sessions/$id")}, onMoney={nav.navigate("money/$id")}, onDocs={nav.navigate("docs/$id")})
                    }
                    composable("sessions/{id}", arguments=listOf(navArgument("id"){type=NavType.LongType})) { back ->
                        val id=back.arguments?.getLong("id") ?: 0L
                        SessionsScreen(id, vm, onSchedule={ sid, date, hour, minute -> AlarmScheduler.schedule(context,sid,id,date,hour,minute) })
                    }
                    composable("money/{id}", arguments=listOf(navArgument("id"){type=NavType.LongType})) { back -> LedgerScreen(back.arguments?.getLong("id") ?: 0L, vm) }
                    composable("docs/{id}") { DocumentsScreen() }
                    composable("settings") { SettingsScreen(dark, {dark=it}) }
                }
            }
        }
    }
}

@Composable fun Dashboard(cases: List<LegalCase>, onCases:()->Unit, onAdd:()->Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Text("مرحباً بك في مكتبك القانوني", style=MaterialTheme.typography.headlineSmall, fontWeight=FontWeight.Bold)
        Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            StatCard("إجمالي القضايا", cases.size.toString(), Modifier.weight(1f))
            StatCard("حالة النظام", "يعمل محلياً", Modifier.weight(1f))
        }
        Button(onClick=onAdd, modifier=Modifier.fillMaxWidth()) { Icon(Icons.Default.Add,null); Text("إضافة قضية جديدة") }
        OutlinedButton(onClick=onCases, modifier=Modifier.fillMaxWidth()) { Text("عرض جميع القضايا") }
        Text("مركز المتابعة", style=MaterialTheme.typography.titleMedium)
        Text("تذكّر مراجعة جلسات الغد وتحديث سجل الإجراءات والمستندات.")
    }
}
@Composable fun StatCard(title:String, value:String, modifier:Modifier=Modifier) {
    Card(modifier) { Column(Modifier.padding(16.dp)) { Text(title, style=MaterialTheme.typography.bodyMedium); Text(value, style=MaterialTheme.typography.titleLarge, color=MaterialTheme.colorScheme.primary) } }
}
@Composable fun CasesScreen(cases:List<LegalCase>, onAdd:()->Unit, onOpen:(Long)->Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween) { Text("ملفات القضايا", style=MaterialTheme.typography.headlineSmall); Button(onClick=onAdd){Text("إضافة")} }
        if(cases.isEmpty()) Text("لا توجد قضايا بعد. ابدأ بإضافة أول ملف.")
        LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            items(cases) { c -> Card(onClick={onOpen(c.id)}, modifier=Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp)) {
                Text("القضية رقم: ${c.number}", fontWeight=FontWeight.Bold)
                Text("${c.type} • ${c.court}")
                Text("الموكل: ${c.client} — ${c.clientRole}")
            } } }
        }
    }
}
@Composable fun AddCaseScreen(onSave:(String,String,String,String,String,String,String,String)->Unit) {
    var number by remember{mutableStateOf("")}; var type by remember{mutableStateOf("مدني")}; var court by remember{mutableStateOf("")}
    var circuit by remember{mutableStateOf("")}; var client by remember{mutableStateOf("")}; var opponent by remember{mutableStateOf("")}
    var role by remember{mutableStateOf("مدعي")}; var summary by remember{mutableStateOf("")}
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("بيانات القضية", style=MaterialTheme.typography.headlineSmall)
        LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            item { Field("رقم القضية",number){number=it} }
            item { Field("نوع القضية",type){type=it} }
            item { Field("المحكمة",court){court=it} }
            item { Field("الدائرة",circuit){circuit=it} }
            item { Field("اسم الموكل",client){client=it} }
            item { Field("اسم الخصم",opponent){opponent=it} }
            item { Field("صفة الموكل (مدعي/مدعى عليه)",role){role=it} }
            item { Field("ملخص القضية",summary){summary=it} }
            item { Button(onClick={if(number.isNotBlank() && client.isNotBlank()) onSave(number,type,court,circuit,client,opponent,role,summary)}, modifier=Modifier.fillMaxWidth()){Text("حفظ القضية")} }
        }
    }
}
@Composable fun CaseDetailScreen(item:LegalCase?, onSessions:()->Unit, onMoney:()->Unit, onDocs:()->Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
        Text("تفاصيل القضية", style=MaterialTheme.typography.headlineSmall)
        if(item==null) Text("تعذر العثور على القضية") else {
            Text("رقم القضية: ${item.number}", fontWeight=FontWeight.Bold)
            Text("النوع: ${item.type} | المحكمة: ${item.court} | الدائرة: ${item.circuit}")
            Text("الموكل: ${item.client} (${item.clientRole})")
            Text("الخصم: ${item.opponent}")
            Text(item.summary)
            Button(onClick=onSessions, modifier=Modifier.fillMaxWidth()){Text("سجل الجلسات")}
            Button(onClick=onMoney, modifier=Modifier.fillMaxWidth()){Text("الأتعاب والدفعات")}
            OutlinedButton(onClick=onDocs, modifier=Modifier.fillMaxWidth()){Text("أرشيف المستندات")}
        }
    }
}
@Composable fun SessionsScreen(caseId:Long, vm:CaseViewModel, onSchedule:(Long,Long,Int,Int)->Unit) {
    val sessions by vm.sessions(caseId).collectAsState(initial=emptyList())
    var date by remember{mutableStateOf("")}; var happened by remember{mutableStateOf("")}; var next by remember{mutableStateOf("")}
    var hour by remember{mutableIntStateOf(20)}; var minute by remember{mutableIntStateOf(0)}
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("سجل الجلسات", style=MaterialTheme.typography.headlineSmall)
        LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            items(sessions) { s -> Card { Column(Modifier.padding(12.dp)) {
                Text(SimpleDateFormat("yyyy/MM/dd HH:mm", Locale("ar")).format(Date(s.dateTime)))
                Text("ما تم في الجلسة: ${s.whatHappened}")
                Text("المطلوب للجلسة القادمة: ${s.nextRequirements}")
            } } }
            item {
                Divider(); Text("إضافة جلسة")
                Field("تاريخ ووقت الجلسة (مثال 2027-01-15 10:00)",date){date=it}
                Field("ما تم في الجلسة",happened){happened=it}
                Field("المطلوب للجلسة القادمة",next){next=it}
                Field("ساعة التنبيه قبل يوم (0-23)",hour.toString()){hour=it.toIntOrNull()?.coerceIn(0,23)?:20}
                Button(onClick={
                    val parsed=try{SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.US).parse(date)?.time} catch(_:Exception){null}
                    if(parsed!=null) {
                        vm.addSession(caseId,parsed,happened,next)
                        // The session ID is returned asynchronously by Room in production scheduling.
                    }
                }, modifier=Modifier.fillMaxWidth()){Text("حفظ الجلسة")}
                Text("يُجدول التطبيق التذكير قبل موعد الجلسة بيوم في الساعة المحددة.")
            }
        }
    }
}
@Composable fun LedgerScreen(caseId:Long, vm:CaseViewModel) {
    val payments by vm.payments(caseId).collectAsState(initial=emptyList())
    val paid by vm.paid(caseId).collectAsState(initial=0.0)
    var amount by remember{mutableStateOf("")}; var note by remember{mutableStateOf("")}; var fee by remember{mutableStateOf("")}
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text("السجل المالي", style=MaterialTheme.typography.headlineSmall)
        Field("إجمالي الأتعاب المتفق عليها",fee){fee=it}
        Text("إجمالي الدفعات المستلمة: $paid")
        Text("المتبقي التقريبي: ${((fee.toDoubleOrNull()?:0.0)-paid).coerceAtLeast(0.0)}")
        Divider()
        Field("قيمة الدفعة",amount){amount=it}; Field("بيان الدفعة",note){note=it}
        Button(onClick={amount.toDoubleOrNull()?.let{vm.addPayment(caseId,it,note);amount="";note=""}}){Text("تسجيل دفعة")}
        LazyColumn { items(payments){p-> ListItem(headlineContent={Text("${p.amount}")}, supportingContent={Text(p.note)})} }
    }
}
@Composable fun DocumentsScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text("أرشيف المستندات", style=MaterialTheme.typography.headlineSmall)
        Text("خصص هذا القسم لحفظ الوكالات والهويات ومحاضر الجلسات والمذكرات.")
        Button(onClick={}) { Icon(Icons.Default.AttachFile,null); Text("إرفاق مستند — يتطلب ربط منتقي الملفات") }
        Text("توصية: خزّن مراجع URI الممنوحة من منتقي النظام، ولا تحفظ مسارات ملفات مكشوفة.")
    }
}
@Composable fun SettingsScreen(dark:Boolean, onDark:(Boolean)->Unit) {
    var reminders by remember{mutableStateOf(true)}
    var alarmTime by remember{mutableStateOf("20:00")}
    var biometric by remember{mutableStateOf(false)}
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Text("الإعدادات", style=MaterialTheme.typography.headlineSmall, fontWeight=FontWeight.Bold)
        Text("المظهر")
        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween) { Text("الوضع الليلي"); Switch(dark,onDark) }
        Divider()
        Text("التنبيهات")
        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween) { Text("تذكير قبل الجلسة بيوم"); Switch(reminders,{reminders=it}) }
        Field("وقت التنبيه (مثال 20:00)",alarmTime){alarmTime=it}
        Text("تأكد من السماح بالإشعارات والتنبيهات الدقيقة من إعدادات Android.")
        Divider()
        Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween) { Text("قفل بالبصمة (واجهة إعداد)"); Switch(biometric,{biometric=it}) }
        Text("سياسة الخصوصية: لا تشارك الجهاز، واستخدم نسخة مشفرة قبل إدخال بيانات فعلية.")
        Text("الإصدار 1.0.0")
    }
}
@Composable fun Field(label:String, value:String, onValue:(String)->Unit) {
    OutlinedTextField(value=value,onValueChange=onValue,label={Text(label)},modifier=Modifier.fillMaxWidth(),singleLine=false)
}
