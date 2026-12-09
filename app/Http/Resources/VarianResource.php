<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class VarianResource extends JsonResource
{
    public function toArray(Request $request): array
    {
        return [
            'id' => $this->id,
            'kode' => $this->kode,
            'nama' => $this->nama,
            'tingkat' => $this->hargaTingkat
                ->map(fn ($t) => (new HargaTingkatResource($t))->resolve())
                ->values(),
        ];
    }
}