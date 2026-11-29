<?php

namespace Database\Seeders;

use App\Models\User;
use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\Hash;

/**
 * Seeder untuk membuat akun admin khusus pengujian lokal.
 *
 * Cara menjalankan:
 *   php artisan db:seed --class=AdminSeeder
 *
 * PENTING: Jangan gunakan seeder ini di lingkungan produksi.
 * Ganti password setelah pertama kali login.
 */
class AdminSeeder extends Seeder
{
    public function run(): void
    {
        // 1. Akun Admin Default
        User::updateOrCreate(
            ['email' => 'admin@lostcampus.com'],
            [
                'name'     => 'Admin LostCampus',
                'email'    => 'admin@lostcampus.com',
                'password' => Hash::make('admin123'),
                'role'     => 'admin',
                'email_verified_at' => now(),
            ]
        );

        // 2. Akun Admin TemuUNRI
        User::updateOrCreate(
            ['email' => 'admin@temuunri.test'],
            [
                'name'     => 'Admin TemuUNRI',
                'email'    => 'admin@temuunri.test',
                'password' => Hash::make('AdminTemu2024!'),
                'role'     => 'admin',
                'email_verified_at' => now(),
            ]
        );

        $this->command->info('✓ Akun admin berhasil dibuat.');
        $this->command->info('  [Akun 1]');
        $this->command->info('  Email   : admin@lostcampus.com');
        $this->command->info('  Password: admin123');
        $this->command->info('  [Akun 2]');
        $this->command->info('  Email   : admin@temuunri.test');
        $this->command->info('  Password: AdminTemu2024!');
    }
}
