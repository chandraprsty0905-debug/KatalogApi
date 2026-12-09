<?php

use Illuminate\Foundation\Application;
use Illuminate\Foundation\Configuration\Exceptions;
use Illuminate\Foundation\Configuration\Middleware;
use Illuminate\Http\Request;
use Illuminate\Validation\ValidationException;

return Application::configure(basePath: dirname(__DIR__))
    ->withRouting(
        web: __DIR__.'/../routes/web.php',
        api: __DIR__.'/../routes/api.php',
        commands: __DIR__.'/../routes/console.php',
        health: '/up',
    )
    ->withMiddleware(function (Middleware $middleware): void {
        // Pemeriksa token Firebase untuk alamat /api/admin/...
        $middleware->alias([
            'admin.firebase' => \App\Http\Middleware\AdminFirebase::class,
        ]);

        // Security headers pada seluruh respons /api/...
        $middleware->api(append: [
            \App\Http\Middleware\SecurityHeaders::class,
        ]);
    })
    ->withExceptions(function (Exceptions $exceptions): void {
        // Semua error di alamat /api/... dijawab dengan JSON, bukan halaman HTML
        $exceptions->shouldRenderJsonWhen(function (Request $request, Throwable $e) {
            return $request->is('api/*') || $request->expectsJson();
        });

        // Error validasi: {"status":"error","pesan":"...","kesalahan":{...}}
        $exceptions->render(function (ValidationException $e, Request $request) {
            if ($request->is('api/*')) {
                return response()->json([
                    'status' => 'error',
                    'pesan' => collect($e->errors())->flatten()->first() ?? 'Data tidak valid.',
                    'kesalahan' => $e->errors(),
                ], 422, [], JSON_UNESCAPED_UNICODE);
            }
        });
    })->create();