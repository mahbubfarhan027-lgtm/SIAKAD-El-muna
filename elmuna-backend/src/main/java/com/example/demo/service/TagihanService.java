package com.example.demo.service;

import com.example.demo.model.JenisTagihan;
import com.example.demo.model.Siswa;
import com.example.demo.model.TagihanSiswa;
import com.example.demo.repository.JenisTagihanRepository;
import com.example.demo.repository.SiswaRepository;
import com.example.demo.repository.TagihanSiswaRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TagihanService {

    private final JenisTagihanRepository jenisTagihanRepository;
    private final TagihanSiswaRepository tagihanSiswaRepository;
    private final SiswaRepository siswaRepository;

    public TagihanService(JenisTagihanRepository jenisTagihanRepository,
                          TagihanSiswaRepository tagihanSiswaRepository,
                          SiswaRepository siswaRepository) {
        this.jenisTagihanRepository = jenisTagihanRepository;
        this.tagihanSiswaRepository = tagihanSiswaRepository;
        this.siswaRepository = siswaRepository;
    }

    public List<JenisTagihan> getAllJenisTagihan() {
        return jenisTagihanRepository.findAll();
    }

    public JenisTagihan tambahJenisTagihan(JenisTagihan jenis) {
        if (jenis.getNamaTagihan() == null || jenis.getNamaTagihan().isBlank()) {
            throw new IllegalArgumentException("Nama tagihan wajib diisi.");
        }
        if (jenis.getNominal() == null || jenis.getNominal() <= 0) {
            throw new IllegalArgumentException("Nominal tagihan harus lebih dari Rp 0.");
        }
        return jenisTagihanRepository.save(jenis);
    }

    public List<TagihanSiswa> getTagihanByNis(String nis) {
        return tagihanSiswaRepository.findBySiswa_Nis(nis);
    }

    public List<TagihanSiswa> getTagihanBelumLunasByNis(String nis) {
        return tagihanSiswaRepository.findBySiswa_NisAndStatusBayarNot(nis, "LUNAS");
    }

    // Menerbitkan tagihan secara massal ke seluruh siswa aktif sesuai jenjang tarif
    @Transactional
    public int generateTagihanMassal(Long jenisTagihanId) {
        JenisTagihan jenis = jenisTagihanRepository.findById(jenisTagihanId)
                .orElseThrow(() -> new IllegalArgumentException("Jenis tagihan tidak ditemukan."));

        List<Siswa> targetSiswa = "SEMUA".equalsIgnoreCase(jenis.getJenjang())
                ? siswaRepository.findByStatusAktifTrue()
                : siswaRepository.findByJenjangAndStatusAktifTrue(jenis.getJenjang());

        int jumlahTerbit = 0;
        for (Siswa s : targetSiswa) {
            // Lewati jika siswa ini sudah pernah diberi tagihan yang sama
            if (!tagihanSiswaRepository.existsBySiswa_NisAndJenisTagihan_Id(s.getNis(), jenis.getId())) {
                TagihanSiswa tagihan = new TagihanSiswa();
                tagihan.setSiswa(s);
                tagihan.setJenisTagihan(jenis);
                tagihan.setTotalTagihan(jenis.getNominal());
                tagihan.setSisaTagihan(jenis.getNominal());
                tagihan.setStatusBayar("BELUM_LUNAS");
                tagihanSiswaRepository.save(tagihan);
                jumlahTerbit++;
            }
        }
        return jumlahTerbit;
    }
}