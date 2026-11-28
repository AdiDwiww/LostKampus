<?php

namespace Database\Seeders;

use App\Models\Category;
use Illuminate\Database\Seeder;

class CategorySeeder extends Seeder
{
    public function run(): void
    {
        $categories = [
            ['name' => 'Elektronik & Gadget', 'slug' => 'elektronik'],
            ['name' => 'Dokumen & Kartu Identitas', 'slug' => 'dokumen'],
            ['name' => 'Dompet & Tas', 'slug' => 'dompet-tas'],
            ['name' => 'Kunci & Kendaraan', 'slug' => 'kunci-kendaraan'],
            ['name' => 'Pakaian & Aksesoris', 'slug' => 'pakaian-aksesoris'],
            ['name' => 'Buku & Alat Tulis', 'slug' => 'buku-alat-tulis'],
            ['name' => 'Lain-lain', 'slug' => 'lain-lain'],
        ];

        foreach ($categories as $cat) {
            Category::firstOrCreate(['slug' => $cat['slug']], $cat);
        }

        $this->command->info('✓ Kategori barang berhasil diisi (' . count($categories) . ' kategori).');
    }
}

