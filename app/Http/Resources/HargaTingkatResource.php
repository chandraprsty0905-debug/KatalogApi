<?php

namespace App\Http\Resources;

use Illuminate\Http\Request;
use Illuminate\Http\Resources\Json\JsonResource;

class HargaTingkatResource extends JsonResource
{
    // max = null : tanpa batas atas. harga = null : konfirmasi admin
    public function toArray(Request $request): array
    {
        return [
            'min' => $this->min_qty,
            'max' => $this->max_qty,
            'harga' => $this->harga,
        ];
    }
}