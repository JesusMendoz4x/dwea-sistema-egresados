import 'package:flutter/foundation.dart';
import 'package:material_ui/material_ui.dart';
import 'package:url_launcher/url_launcher.dart';
import 'package:webview_flutter/webview_flutter.dart';

const _urlDesarrollo = 'http://10.0.2.2:8080/sistema-residentes-war/';
const _urlConfigurada = String.fromEnvironment('PORTAL_URL');

void main() => runApp(const PortalEgresadosApp());

class PortalEgresadosApp extends StatelessWidget {
  const PortalEgresadosApp({super.key});

  @override
  Widget build(BuildContext context) {
    final base = _basePortal();
    return MaterialApp(
      title: 'Portal de egresados',
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: const Color(0xFF285075)),
        scaffoldBackgroundColor: const Color(0xFFF5F7FA),
      ),
      home: base == null
          ? const Scaffold(
              body: Center(
                child: Padding(
                  padding: EdgeInsets.all(24),
                  child: Text(
                    'Configura la dirección HTTPS del portal para abrir la app.',
                  ),
                ),
              ),
            )
          : _Portal(base: base),
    );
  }
}

Uri? _basePortal() {
  final url = _urlConfigurada.isEmpty && kDebugMode
      ? _urlDesarrollo
      : _urlConfigurada.trim();
  final base = Uri.tryParse(url);
  if (base == null ||
      base.host.isEmpty ||
      base.userInfo.isNotEmpty ||
      base.hasQuery ||
      base.hasFragment ||
      (base.scheme != 'https' && !(kDebugMode && base.scheme == 'http'))) {
    return null;
  }
  return base.replace(
    path: base.path.endsWith('/') ? base.path : '${base.path}/',
  );
}

enum _Seccion {
  vacantes('Vacantes', Icons.work_outline),
  noticias('Noticias', Icons.newspaper_outlined),
  empresas('Empresas', Icons.apartment_outlined),
  mensajeria('Mensajes', Icons.chat_bubble_outline),
  notificaciones('Avisos', Icons.notifications_outlined),
  perfil('Perfil', Icons.person_outline);

  const _Seccion(this.etiqueta, this.icono);
  final String etiqueta;
  final IconData icono;

  String get ruta => 'vistas/egresado/$name.xhtml';
}

class _Portal extends StatefulWidget {
  const _Portal({required this.base});

  final Uri base;

  @override
  State<_Portal> createState() => _PortalState();
}

class _PortalState extends State<_Portal> {
  late final WebViewController _web;
  late Uri _destino;
  _Seccion? _seccion;
  int _progreso = 0;
  bool _error = false;
  bool _puedeVolver = false;
  int _navegacion = 0;

  @override
  void initState() {
    super.initState();
    _destino = widget.base.resolve(_Seccion.vacantes.ruta);
    _web = WebViewController();
    _iniciar();
  }

  Future<void> _iniciar() async {
    try {
      await _web.setJavaScriptMode(JavaScriptMode.unrestricted);
      final agente = await _web.getUserAgent();
      if (agente != null) {
        await _web.setUserAgent('$agente PortalEgresadosFlutter');
      }
      await _web.setNavigationDelegate(
        NavigationDelegate(
          onNavigationRequest: _permitirNavegacion,
          onPageStarted: (url) {
            if (!mounted) return;
            final uri = Uri.tryParse(url);
            if (uri != null && _esPortal(uri)) _destino = uri;
            _navegacion++;
            setState(() {
              _error = false;
              _progreso = 0;
            });
          },
          onPageFinished: _actualizarSeccion,
          onProgress: (valor) {
            if (mounted) setState(() => _progreso = valor);
          },
          onWebResourceError: (error) {
            if (error.isForMainFrame == true && mounted) {
              setState(() => _error = true);
            }
          },
          onHttpError: (error) {
            if (error.request?.uri == _destino && mounted) {
              setState(() => _error = true);
            }
          },
        ),
      );
      await _web.loadRequest(_destino);
    } on Exception {
      if (mounted) setState(() => _error = true);
    }
  }

  bool _esPortal(Uri uri) =>
      uri.scheme == widget.base.scheme &&
      uri.host == widget.base.host &&
      uri.port == widget.base.port &&
      uri.path.startsWith(widget.base.path);

  NavigationDecision _permitirNavegacion(NavigationRequest peticion) {
    final uri = Uri.tryParse(peticion.url);
    if (uri != null && _esPortal(uri)) return NavigationDecision.navigate;
    if (uri != null &&
        peticion.isMainFrame &&
        const {'https', 'mailto', 'tel'}.contains(uri.scheme)) {
      _abrirEnlace(uri);
    }
    return NavigationDecision.prevent;
  }

  Future<void> _abrirEnlace(Uri uri) async {
    var abierto = false;
    try {
      abierto = await launchUrl(uri, mode: LaunchMode.externalApplication);
    } on Exception {
      // El dispositivo puede carecer de una aplicación para esta dirección.
    }
    if (!abierto && mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('No se pudo abrir el enlace.')),
      );
    }
  }

  Future<void> _actualizarSeccion(String url) async {
    final navegacion = _navegacion;
    final uri = Uri.tryParse(url);
    _Seccion? seccion;
    if (uri != null && _esPortal(uri)) {
      final ruta = uri.path.substring(widget.base.path.length).split(';').first;
      for (final candidata in _Seccion.values) {
        if (candidata.ruta == ruta) seccion = candidata;
      }
    }
    final puedeVolver = await _web.canGoBack();
    if (!mounted || navegacion != _navegacion) return;
    setState(() {
      _seccion = seccion;
      _puedeVolver = puedeVolver;
    });
  }

  Future<void> _reintentar() async {
    setState(() {
      _error = false;
      _progreso = 0;
    });
    await _iniciar();
  }

  @override
  Widget build(BuildContext context) {
    final seccion = _seccion;
    return PopScope(
      canPop: !_puedeVolver,
      onPopInvokedWithResult: (salio, _) {
        if (!salio && _puedeVolver) _web.goBack();
      },
      child: Scaffold(
        appBar: AppBar(
          title: Text(seccion?.etiqueta ?? 'Portal de egresados'),
          actions: [
            IconButton(
              tooltip: 'Recargar',
              onPressed: _error ? _reintentar : _web.reload,
              icon: const Icon(Icons.refresh),
            ),
          ],
        ),
        body: SafeArea(
          bottom: seccion == null,
          child: Stack(
            children: [
              WebViewWidget(controller: _web),
              if (_progreso < 100 && !_error)
                LinearProgressIndicator(value: _progreso / 100),
              if (_error)
                ColoredBox(
                  color: Theme.of(context).scaffoldBackgroundColor,
                  child: Center(
                    child: Padding(
                      padding: const EdgeInsets.all(24),
                      child: Column(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          const Text(
                            'No se pudo cargar el portal. Comprueba la conexión con el servidor.',
                            textAlign: TextAlign.center,
                          ),
                          const SizedBox(height: 16),
                          FilledButton(
                            onPressed: _reintentar,
                            child: const Text('Reintentar'),
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
            ],
          ),
        ),
        bottomNavigationBar: seccion == null
            ? null
            : NavigationBar(
                selectedIndex: seccion.index,
                labelBehavior:
                    NavigationDestinationLabelBehavior.onlyShowSelected,
                onDestinationSelected: (indice) {
                  if (indice != seccion.index) {
                    _web.loadRequest(
                      widget.base.resolve(_Seccion.values[indice].ruta),
                    );
                  }
                },
                destinations: [
                  for (final pagina in _Seccion.values)
                    NavigationDestination(
                      icon: Icon(pagina.icono),
                      label: pagina.etiqueta,
                    ),
                ],
              ),
      ),
    );
  }
}
