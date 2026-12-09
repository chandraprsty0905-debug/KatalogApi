<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class ProdukResource extends JsonResource
{
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'layananId' => $this->layanan_id,
            'nama' => $this->nama,
            'custom' => $this->tipe === 'custom',
            'terlaris' => $this->is_terlaris,
            'varian' => $this->varian
                ->map(fn ($v) => (new VarianResource($v))->resolve())
                ->values(),
            'spesifikasi' => $this->spesifikasiGrup
                ->map(fn ($g) => (new SpesifikasiGrupResource($g))->resolve())
                ->values(),
        ];
    }
}