<?php

namespace App\Http\Middleware;

use App\Models\PersonalAccessToken;
use Closure;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;
use Symfony\Component\HttpFoundation\Response;

class AuthenticateApiToken
{
    /**
     * Handle an incoming request for API token authentication.
     */
    public function handle(Request $request, Closure $next): Response
    {
        $token = $request->bearerToken();

        if (! $token) {
            $token = $request->input('api_token');
        }

        if (! $token) {
            return response()->json([
                'success' => false,
                'message' => 'Unauthenticated. Token otentikasi tidak disediakan.',
            ], 401);
        }

        $tokenRecord = PersonalAccessToken::findToken($token);

        if (! $tokenRecord || ! $tokenRecord->tokenable) {
            return response()->json([
                'success' => false,
                'message' => 'Token tidak valid atau telah kedaluwarsa. Silakan login kembali.',
            ], 401);
        }

        $user = $tokenRecord->tokenable;

        Auth::setUser($user);
        $request->setUserResolver(fn () => $user);
        $request->attributes->set('currentAccessToken', $tokenRecord);

        return $next($request);
    }
}

