<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class SimpanPesananRequest extends FormRequest
{
    public function authorize(): bool
    {
        return true;
    }

    public function rules(): array
    {
        return [
            'namaPemesan' => ['required', 'string', 'max:100'],
            'produkId' => ['required', 'integer', 'exists:produk,id'],
            'varianId' => ['required', 'integer', 'exists:varian,id'],
            'warnaNama' => ['nullable', 'string', 'max:50'],
            'warnaHex' => ['required', 'regex:/^#[0-9A-Fa-f]{6}$/'],
            'ukuran' => ['required', 'array', 'min:1'],
            'ukuran.*.ukuran' => ['required', 'string', 'exists:ukuran,nama'],
            'ukuran.*.jumlah' => ['required', 'integer', 'min:1', 'max:9999'],
            'spesifikasi' => ['nullable', 'array'],
            'spesifikasi.*.grup' => ['required', 'string', 'max:50'],
            'spesifikasi.*.pilihan' => ['required', 'string', 'max:100'],
            'catatan' => ['nullable', 'string', 'max:1000'],
        ];
    }

    public function messages(): array
    {
        return [
            'required' => ':attribute wajib diisi.',
            'string' => ':attribute harus berupa teks.',
            'integer' => ':attribute harus berupa angka bulat.',
            'array' => ':attribute tidak valid.',
            'max.string' => ':attribute maksimal :max karakter.',
            'max.numeric' => ':attribute maksimal :max.',
            'min.numeric' => ':attribute minimal :min.',
            'min.array' => ':attribute minimal :min item.',
            'exists' => ':attribute tidak ditemukan.',
            'regex' => 'Format :attribute tidak valid (contoh: #0D52DC).',
        ];
    }

    public function attributes(): array
    {
        return [
            'namaPemesan' => 'Nama pemesan',
            'produkId' => 'Produk',
            'varianId' => 'Varian',
            'warnaNama' => 'Nama warna',
            'warnaHex' => 'Kode warna',
            'ukuran' => 'Ukuran',
            'ukuran.*.ukuran' => 'Ukuran',
            'ukuran.*.jumlah' => 'Jumlah',
            'spesifikasi.*.grup' => 'Grup spesifikasi',
            'spesifikasi.*.pilihan' => 'Pilihan spesifikasi',
            'catatan' => 'Catatan',
        ];
    }
}