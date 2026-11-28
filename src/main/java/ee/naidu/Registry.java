package ee.naidu;

import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class Registry {
    record NewMeter(String address, String apartment, String kind, String unit, String reference, Boolean manual) {}
    private final JdbcTemplate db;
    Registry(JdbcTemplate db) { this.db = db; }

    @Transactional
    public void add(Readings.Account account, NewMeter meter) {
        if (!account.manager()) throw Readings.error(HttpStatus.FORBIDDEN, "FORBIDDEN");
        var units = Map.of("COLD_WATER", Set.of("m³"), "HOT_WATER", Set.of("m³"), "ELECTRICITY", Set.of("kWh"), "HEATING", Set.of("kWh", "MWh"), "GAS", Set.of("m³"));
        if (meter.kind() == null || meter.unit() == null || !units.containsKey(meter.kind()) || !units.get(meter.kind()).contains(meter.unit()) || meter.manual() == null)
            throw Readings.error(HttpStatus.BAD_REQUEST, "INVALID_METER");
        String address = text(meter.address(), 160);
        String number = text(meter.apartment(), 30);
        String reference = text(meter.reference(), 60);
        long building = db.queryForObject("insert into building(company_id,address) values (?,?) on conflict(company_id,address) do update set address=excluded.address returning id", Long.class, account.company(), address);
        long apartment = db.queryForObject("insert into apartment(building_id,number) values (?,?) on conflict(building_id,number) do update set number=excluded.number returning id", Long.class, building, number);
        int inserted = db.update("insert into meter(apartment_id,kind,unit,manual,reference) values (?,?,?,?,?) on conflict(apartment_id,reference) do nothing", apartment, meter.kind(), meter.unit(), meter.manual(), reference);
        if (inserted == 0) throw Readings.error(HttpStatus.CONFLICT, "DUPLICATE_METER");
    }

    private String text(String raw, int limit) {
        if (raw == null || raw.isBlank() || raw.length() > limit || raw.chars().anyMatch(Character::isISOControl))
            throw Readings.error(HttpStatus.BAD_REQUEST, "INVALID_METER");
        return raw.strip();
    }
}
