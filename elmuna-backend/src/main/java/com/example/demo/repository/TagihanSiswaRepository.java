package com.example.demo.repository;

import com.example.demo.model.TagihanSiswa;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface TagihanSiswaRepository extends JpaRepository<TagihanSiswa, Long> {

    List<TagihanSiswa> findBySiswa_Nis(String nis);

    // Mengambil tagihan siswa yang belum lunas (BELUM_LUNAS atau CICIL) untuk loket kasir
    List<TagihanSiswa> findBySiswa_NisAndStatusBayarNot(String nis, String statusBayar);

    // Mencegah duplikasi tagihan saat TU menekan tombol Terbitkan Tagihan Massal
    boolean existsBySiswa_NisAndJenisTagihan_Id(String nis, Long jenisTagihanId);

    // Menghitung total seluruh tunggakan siswa untuk kartu ringkasan Dashboard
    @Query("SELECT COALESCE(SUM(t.sisaTagihan), 0) FROM TagihanSiswa t WHERE t.statusBayar <> 'LUNAS'")
    Long sumTotalTunggakan();
}