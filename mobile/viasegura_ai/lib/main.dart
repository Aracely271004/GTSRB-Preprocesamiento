import "package:flutter/foundation.dart";
import 'package:material_ui/material_ui.dart';
import 'package:flutter/services.dart';

void main() =>
    runApp(const MaterialApp(debugShowCheckedModeBanner: false, home: Home()));

class Diagnostic extends StatefulWidget {
  const Diagnostic({super.key});
  @override
  State<Diagnostic> createState() => _DiagnosticState();
}

class _DiagnosticState extends State<Diagnostic> {
  bool busy = false;
  String output = '';

  Future<void> run(String method) async {
    setState(() {
      busy = true;
      output = 'Procesando…';
    });
    try {
      output =
          await const MethodChannel('vision').invokeMethod<String>(method) ??
          '';
    } catch (error) {
      output = error.toString();
    } finally {
      if (mounted) setState(() => busy = false);
    }
  }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('VíaSegura AI')),
    body: ListView(
      padding: const EdgeInsets.all(20),
      children: [
        const Text(
          'Diagnóstico experimental · GTSRB\nPendiente de validación en Perú.',
        ),
        const SizedBox(height: 20),
        FilledButton(
          onPressed: busy ? null : () => run('image'),
          child: const Text('Elegir imagen'),
        ),
        OutlinedButton(
          onPressed: busy ? null : () => run('smoke'),
          child: const Text('Verificar paridad'),
        ),
        if (kDebugMode)
          TextButton(
            onPressed: busy ? null : () => run("report"),
            child: const Text("Último lote local"),
          ),
        SelectableText(output),
      ],
    ),
  );
}

class Home extends StatelessWidget {
  const Home({super.key});
  @override
  Widget build(BuildContext context) => Theme(
    data: ThemeData.dark().copyWith(
      scaffoldBackgroundColor: const Color(0xff0c191f),
    ),
    child: const Live(),
  );
}

class Live extends StatefulWidget {
  const Live({super.key});
  @override
  State<Live> createState() => _LiveState();
}

class _LiveState extends State<Live> with WidgetsBindingObserver {
  bool visible = true, granted = false, running = false, requesting = false;
  String? issue;
  MethodChannel? bridge;
  List<String>? hits;
  List<double> stats = [];
  int serial = 0;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (mounted) permission();
    });
  }

  Future<void> permission() async {
    if (requesting || !visible) return;
    requesting = true;
    try {
      final status = await const MethodChannel('vision')
          .invokeMethod<String>('permission');
      if (mounted) {
        setState(() {
          granted = status == 'ok';
          issue = granted ? null : status;
        });
      }
    } on PlatformException catch (e) {
      if (mounted) setState(() => issue = e.message);
    } finally {
      requesting = false;
    }
  }

  bool audible = false;
  String voice = 'Buscando voz local…';

  void release() {
    audible = false;
    voice = 'Buscando voz local…';
    bridge?.invokeMethod<void>('sound', false);
    serial++;
    bridge?.setMethodCallHandler(null);
    bridge = null;
    running = false;
    hits = null;
    stats = [];
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed &&
        ModalRoute.of(context)?.isCurrent == true) {
      setState(() => visible = true);
      permission();
    } else if (state == AppLifecycleState.paused ||
        state == AppLifecycleState.hidden) {
      setState(() {
        visible = false;
        release();
      });
    }
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    release();
    super.dispose();
  }

  void attach(int id) {
    final channel = MethodChannel('rear/$id');
    bridge = channel;
    channel.setMethodCallHandler((call) async {
      if (!mounted || channel != bridge) return;
      setState(() {
        switch (call.method) {
          case 'voice':
            voice = call.arguments as String;
            if (voice.startsWith('Sin voz')) audible = false;
          case 'failure':
            issue = 'No se pudo iniciar la cámara o el reconocimiento. Comprueba los permisos y vuelve a intentar.';
            granted = false;
            release();
          case 'stats':
            stats = List<double>.from(call.arguments as List);
          case 'hits':
            if (running) hits = List<String>.from(call.arguments as List);
        }
      });
    });
    channel.invokeMethod<String>('voiceState').then((value) {
      if (mounted && bridge == channel && value != null) {
        setState(() => voice = value);
      }
    });
    setState(() {});
  }

  Future<void> diagnostics() async {
    setState(() {
      visible = false;
      release();
    });
    await Navigator.push(
      context,
      MaterialPageRoute<void>(builder: (_) => const Diagnostic()),
    );
    if (mounted) {
      setState(() => visible = true);
      permission();
    }
  }

  @override
  Widget build(BuildContext context) {
    const mint = Color(0xff66f2cc);
    final state = !granted
        ? 'Cámara inactiva'
        : !running
        ? 'Vista previa'
        : hits == null
        ? 'Analizando…'
        : hits!.isEmpty
        ? 'Sin detecciones'
        : '${hits!.length} señales detectadas';
    final landscape =
        MediaQuery.orientationOf(context) == Orientation.landscape;
    final panel = Padding(
      padding: const EdgeInsets.all(14),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Row(
            children: [
              const Icon(Icons.route_rounded, color: mint),
              const SizedBox(width: 8),
              const Expanded(
                child: Text(
                  'VíaSegura AI',
                  style: TextStyle(fontSize: 19, fontWeight: FontWeight.w700),
                ),
              ),
              IconButton(
                tooltip: audible ? 'Silenciar' : 'Activar voz local',
                icon: Icon(
                  audible
                      ? Icons.volume_up_outlined
                      : Icons.volume_off_outlined,
                  color: audible ? mint : null,
                ),
                onPressed:
                    bridge == null ||
                        !(voice.startsWith('Lista') ||
                            voice.startsWith('Prueba'))
                    ? null
                    : () {
                        setState(() => audible = !audible);
                        bridge?.invokeMethod<void>('sound', audible);
                      },
              ),
              IconButton(
                onPressed: diagnostics,
                tooltip: 'Fotografías y diagnóstico',
                icon: const Icon(Icons.photo_library_outlined),
              ),
            ],
          ),
          if (bridge != null)
            Row(
              children: [
                Expanded(
                  child: Text(voice, style: const TextStyle(fontSize: 12)),
                ),
                if (audible && !running)
                  TextButton(
                    onPressed: () => bridge?.invokeMethod<void>('sample'),
                    child: const Text('Probar voz'),
                  ),
              ],
            ),
          Text(
            state,
            style: const TextStyle(
              fontSize: 17,
              color: mint,
              fontWeight: FontWeight.w600,
            ),
          ),
          Text(
            stats.isEmpty
                ? "Midiendo vista previa…"
                : '${stats[0].toStringAsFixed(1)} FPS vista · ${running ? stats[1].toStringAsFixed(1) : "—"} inf/s · ${running && stats[2] > 0 ? stats[2].round() : "—"} ms',
            style: const TextStyle(fontSize: 12),
          ),
          SizedBox(
            height: running ? 54 : 0,
            child: SingleChildScrollView(
              child: Text((hits ?? <String>[]).join('\n')),
            ),
          ),
          const SizedBox(height: 10),
          FilledButton.icon(
            style: FilledButton.styleFrom(
              backgroundColor: running ? Colors.white : mint,
              foregroundColor: Colors.black,
              minimumSize: const Size(0, 48),
            ),
            onPressed: bridge == null
                ? null
                : () {
                    setState(() {
                      running = !running;
                      hits = null;
                      stats = [];
                    });
                    bridge?.invokeMethod<void>('set', running);
                  },
            icon: Icon(running ? Icons.stop_rounded : Icons.play_arrow_rounded),
            label: Text(running ? 'Detener' : 'Iniciar reconocimiento'),
          ),
          const SizedBox(height: 8),
          const Text(
            'Prototipo experimental de asistencia visual y auditiva. No sustituye la atención del conductor.',
            style: TextStyle(color: Colors.white70, fontSize: 12),
          ),
        ],
      ),
    );
    return Scaffold(
      body: SafeArea(
        child: Flex(
          direction: landscape ? Axis.horizontal : Axis.vertical,
          children: [
            Expanded(
              child: ColoredBox(
                color: Colors.black,
                child: SizedBox.expand(
                  child: !visible
                      ? null
                      : granted
                      ? AndroidView(
                          key: ValueKey(serial),
                          viewType: 'rear',
                          onPlatformViewCreated: attach,
                        )
                      : Center(
                          child: Padding(
                            padding: const EdgeInsets.all(18),
                            child: Column(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                Text(
                                  issue == 'settings'
                                      ? 'Habilita la cámara en Permisos de la aplicación.'
                                      : issue == 'retry' || issue == null
                                      ? 'Se requiere acceso a la cámara trasera.'
                                      : issue!,
                                  textAlign: TextAlign.center,
                                ),
                                TextButton(
                                  onPressed: issue == 'settings'
                                      ? () =>
                                            const MethodChannel('vision')
                                                .invokeMethod<void>('settings')
                                      : permission,
                                  child: Text(
                                    issue == 'settings'
                                        ? 'Abrir ajustes'
                                        : 'Permitir cámara',
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ),
                ),
              ),
            ),
            if (landscape)
              SizedBox(width: 300, child: SingleChildScrollView(child: panel))
            else
              panel,
          ],
        ),
      ),
    );
  }
}
