<?php

use App\Http\Controllers\Api\AdminApiController;
use App\Http\Controllers\Api\AuthController;
use App\Http\Controllers\Api\ChatApiController;
use App\Http\Controllers\Api\ClaimApiController;
use App\Http\Controllers\Api\HistoryApiController;
use App\Http\Controllers\Api\ReportApiController;
use Illuminate\Support\Facades\Route;

/*
|--------------------------------------------------------------------------
| REST API Routes - LOSTCAMPUS (TemuUNRI Android)
|--------------------------------------------------------------------------
|
| Rute API khusus aplikasi Android native LOSTCAMPUS.
| Semua response dikembalikan dalam format JSON standar.
|
*/

// --- RUTE PUBLIK ---
Route::prefix('auth')->group(function () {
    Route::post('/login', [AuthController::class, 'login']);
    Route::post('/register', [AuthController::class, 'register']);
});

// Daftar laporan publik dan kategori dapat diakses tanpa login (atau dengan token opsional)
Route::get('/reports', [ReportApiController::class, 'index']);
Route::get('/reports/{id}', [ReportApiController::class, 'show']);
Route::get('/categories', [ReportApiController::class, 'categories']);


// --- RUTE TERPROTEKSI (MEMERLUKAN TOKEN AUTENTIKASI) ---
Route::middleware('auth.api')->group(function () {

    // 1. AUTENTIKASI & PROFIL
    Route::prefix('auth')->group(function () {
        Route::post('/logout', [AuthController::class, 'logout']);
        Route::get('/me', [AuthController::class, 'me']);
        Route::post('/profile', [AuthController::class, 'updateProfile']);
        Route::put('/profile', [AuthController::class, 'updateProfile']);
        Route::delete('/profile/foto', [AuthController::class, 'destroyFoto']);
    });

    // 2. LAPORAN (CRUD & TINDAKAN)
    Route::post('/reports', [ReportApiController::class, 'store']);
    Route::post('/reports/{id}', [ReportApiController::class, 'update']);
    Route::put('/reports/{id}', [ReportApiController::class, 'update']);
    Route::delete('/reports/{id}', [ReportApiController::class, 'destroy']);
    Route::patch('/reports/{id}/mark-as-found', [ReportApiController::class, 'markAsFound']);

    // 3. KLAIM KEPEMILIKAN
    Route::get('/claims', [ClaimApiController::class, 'index']);
    Route::get('/claims/incoming', [ClaimApiController::class, 'incoming']);
    Route::post('/reports/{reportId}/claims', [ClaimApiController::class, 'store']);
    Route::get('/claims/{id}', [ClaimApiController::class, 'show']);
    Route::patch('/claims/{id}/decision', [ClaimApiController::class, 'decide']);

    // 4. RIWAYAT & DASHBOARD MAHASISWA
    Route::prefix('history')->group(function () {
        Route::get('/reports', [HistoryApiController::class, 'reports']);
        Route::get('/claims', [HistoryApiController::class, 'claims']);
    });
    Route::get('/user/dashboard', [HistoryApiController::class, 'dashboard']);

    // 5. CHAT (PERCAKAPAN & PESAN)
    Route::get('/conversations', [ChatApiController::class, 'conversations']);
    Route::get('/conversations/unread-summary', [ChatApiController::class, 'unreadSummary']);
    Route::post('/reports/{reportId}/conversations', [ChatApiController::class, 'start']);
    Route::get('/conversations/{id}', [ChatApiController::class, 'show']);
    Route::get('/conversations/{id}/messages', [ChatApiController::class, 'messages']);
    Route::post('/conversations/{id}/messages', [ChatApiController::class, 'sendMessage']);

    // 6. ADMIN (DILINDUNGI auth.api DAN admin.api)
    Route::prefix('admin')->middleware('admin.api')->group(function () {
        Route::get('/dashboard', [AdminApiController::class, 'dashboard']);
        Route::get('/reports', [AdminApiController::class, 'reports']);
        Route::post('/reports/{id}/approve', [AdminApiController::class, 'approveReport']);
        Route::post('/reports/{id}/reject', [AdminApiController::class, 'rejectReport']);
        Route::post('/reports/{id}/takedown', [AdminApiController::class, 'takedownReport']);
        Route::delete('/reports/{id}', [AdminApiController::class, 'destroyReport']);

        Route::get('/claims', [AdminApiController::class, 'claims']);
        Route::post('/claims/{id}/approve', [AdminApiController::class, 'approveClaim']);
        Route::post('/claims/{id}/reject', [AdminApiController::class, 'rejectClaim']);
    });

});

