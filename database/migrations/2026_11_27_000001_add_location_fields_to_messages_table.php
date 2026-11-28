<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * Run the migrations.
     */
    public function up(): void
    {
        Schema::table('messages', function (Blueprint $table) {
            if (! Schema::hasColumn('messages', 'type')) {
                $table->string('type', 20)->default('text')->after('sender_id');
            }
            if (! Schema::hasColumn('messages', 'latitude')) {
                $table->decimal('latitude', 10, 7)->nullable()->after('body');
            }
            if (! Schema::hasColumn('messages', 'longitude')) {
                $table->decimal('longitude', 10, 7)->nullable()->after('latitude');
            }
            if (! Schema::hasColumn('messages', 'location_name')) {
                $table->string('location_name', 255)->nullable()->after('longitude');
            }
            if (! Schema::hasColumn('messages', 'location_address')) {
                $table->string('location_address', 500)->nullable()->after('location_name');
            }
        });
    }

    /**
     * Reverse the migrations.
     */
    public function down(): void
    {
        Schema::table('messages', function (Blueprint $table) {
            $table->dropColumn([
                'type',
                'latitude',
                'longitude',
                'location_name',
                'location_address',
            ]);
        });
    }
};
