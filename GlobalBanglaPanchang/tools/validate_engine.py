#!/usr/bin/env python3
"""Python mirror of the Kotlin Panchang engine, checked against published festival dates (2022-2025).
Run: python3 tools/validate_engine.py   (exit code 0 = all reference dates match)"""
"""Python reference of the Kotlin engine (used only to validate formulas)."""
import math, datetime
D2R = math.pi / 180.0
J2000 = 2451545.0

def n360(x): return x % 360.0

def delta_t(y):
    if y < 1800:
        t = y - 1700
        return 8.83 + 0.1603*t - 0.0059285*t*t + 0.00013336*t**3 - t**4/1174000.0
    if y < 1860:
        t = y - 1800
        return (13.72 - 0.332447*t + 0.0068612*t**2 + 0.0041116*t**3 - 0.00037436*t**4
                + 0.0000121272*t**5 - 0.0000001699*t**6 + 0.000000000875*t**7)
    if y < 1900:
        t = y - 1860
        return 7.62 + 0.5737*t - 0.251754*t**2 + 0.01680668*t**3 - 0.0004473624*t**4 + t**5/233174.0
    if y < 1920:
        t = y - 1900
        return -2.79 + 1.494119*t - 0.0598939*t**2 + 0.0061966*t**3 - 0.000197*t**4
    if y < 1941:
        t = y - 1920
        return 21.20 + 0.84493*t - 0.076100*t**2 + 0.0020936*t**3
    if y < 1961:
        t = y - 1950
        return 29.07 + 0.407*t - t**2/233.0 + t**3/2547.0
    if y < 1986:
        t = y - 1975
        return 45.45 + 1.067*t - t**2/260.0 - t**3/718.0
    if y < 2005:
        t = y - 2000
        return 63.86 + 0.3345*t - 0.060374*t**2 + 0.0017275*t**3 + 0.000651814*t**4 + 0.00002373599*t**5
    if y < 2050:
        t = y - 2000
        return 62.92 + 0.32217*t + 0.005589*t**2
    if y < 2150:
        u = (y - 1820) / 100.0
        return -20 + 32*u*u - 0.5628*(2150 - y)
    u = (y - 1820) / 100.0
    return -20 + 32*u*u

def t_cent(jd_ut):
    y = 2000.0 + (jd_ut - J2000) / 365.25
    return (jd_ut + delta_t(y)/86400.0 - J2000) / 36525.0

def sun_lon(jd):
    T = t_cent(jd)
    L0 = 280.46646 + 36000.76983*T + 0.0003032*T*T
    M = (357.52911 + 35999.05029*T - 0.0001537*T*T) * D2R
    C = ((1.914602 - 0.004817*T - 0.000014*T*T)*math.sin(M) + (0.019993 - 0.000101*T)*math.sin(2*M)
         + 0.000289*math.sin(3*M))
    return n360(L0 + C - 0.00569)

MOON_LR = [
(0,0,1,0,6288774),(2,0,-1,0,1274027),(2,0,0,0,658314),(0,0,2,0,213618),(0,1,0,0,-185116),
(0,0,0,2,-114332),(2,0,-2,0,58793),(2,-1,-1,0,57066),(2,0,1,0,53322),(2,-1,0,0,45758),
(0,1,-1,0,-40923),(1,0,0,0,-34720),(0,1,1,0,-30383),(2,0,0,-2,15327),(0,0,1,2,-12528),
(0,0,1,-2,10980),(4,0,-1,0,10675),(0,0,3,0,10034),(4,0,-2,0,8548),(2,1,-1,0,-7888),
(2,1,0,0,-6766),(1,0,-1,0,-5163),(1,1,0,0,4987),(2,-1,1,0,4036),(2,0,2,0,3994),
(4,0,0,0,3861),(2,0,-3,0,3665),(0,1,-2,0,-2689),(2,0,-1,2,-2602),(2,-1,-2,0,2390),
(1,0,1,0,-2348),(2,-2,0,0,2236),(0,1,2,0,-2120),(0,2,0,0,-2069),(2,-2,-1,0,2048),
(2,0,1,-2,-1773),(2,0,0,2,-1595),(4,-1,-1,0,1215),(0,0,2,2,-1110),(3,0,-1,0,-892),
(2,1,1,0,-810),(4,-1,-2,0,759),(0,2,-1,0,-713),(2,2,-1,0,-700),(2,1,-2,0,691),
(2,-1,0,-2,596),(4,0,1,0,549),(0,0,4,0,537),(4,-1,0,0,520),(1,0,-2,0,-487),
(2,1,0,-2,-399),(0,0,2,-2,-381),(1,1,1,0,351),(3,0,-2,0,-340),(4,0,-3,0,330),
(2,-1,2,0,327),(0,2,1,0,-323),(1,1,-1,0,299),(2,0,3,0,294)]
MOON_B = [
(0,0,0,1,5128122),(0,0,1,1,280602),(0,0,1,-1,277693),(2,0,0,-1,173237),(2,0,-1,1,55413),
(2,0,-1,-1,46271),(2,0,0,1,32573),(0,0,2,1,17198),(2,0,1,-1,9266),(0,0,2,-1,8822),
(2,-1,0,-1,8216),(2,0,-2,-1,4324),(2,0,1,1,4200),(2,1,0,-1,-3359)]

def moon_args(T):
    Lp = 218.3164477 + 481267.88123421*T - 0.0015786*T*T + T**3/538841.0 - T**4/65194000.0
    D = 297.8501921 + 445267.1114034*T - 0.0018819*T*T + T**3/545868.0 - T**4/113065000.0
    M = 357.5291092 + 35999.0502909*T - 0.0001536*T*T + T**3/24490000.0
    Mp = 134.9633964 + 477198.8675055*T + 0.0087414*T*T + T**3/69699.0 - T**4/14712000.0
    F = 93.2720950 + 483202.0175233*T - 0.0036539*T*T - T**3/3526000.0 + T**4/863310000.0
    return Lp, D, M, Mp, F

def moon_lon(jd):
    T = t_cent(jd)
    Lp, D, M, Mp, F = moon_args(T)
    E = 1 - 0.002516*T - 0.0000074*T*T
    Dr, Mr, Mpr, Fr = D*D2R, M*D2R, Mp*D2R, F*D2R
    s = 0.0
    for d, m, mp, f, c in MOON_LR:
        e = E if abs(m) == 1 else (E*E if abs(m) == 2 else 1.0)
        s += c * e * math.sin(d*Dr + m*Mr + mp*Mpr + f*Fr)
    A1 = (119.75 + 131.849*T) * D2R
    A2 = (53.09 + 479264.290*T) * D2R
    s += 3958*math.sin(A1) + 1962*math.sin((Lp - F)*D2R) + 318*math.sin(A2)
    return n360(Lp + s/1e6)

def moon_lat(jd):
    T = t_cent(jd)
    Lp, D, M, Mp, F = moon_args(T)
    E = 1 - 0.002516*T - 0.0000074*T*T
    Dr, Mr, Mpr, Fr = D*D2R, M*D2R, Mp*D2R, F*D2R
    s = 0.0
    for d, m, mp, f, c in MOON_B:
        e = E if abs(m) == 1 else (E*E if abs(m) == 2 else 1.0)
        s += c * e * math.sin(d*Dr + m*Mr + mp*Mpr + f*Fr)
    A1 = (119.75 + 131.849*T) * D2R
    A3 = (313.45 + 481266.484*T) * D2R
    s += (-2235*math.sin(Lp*D2R) + 382*math.sin(A3) + 175*math.sin(A1 - Fr) + 175*math.sin(A1 + Fr)
          + 127*math.sin((Lp - Mp)*D2R) - 115*math.sin((Lp + Mp)*D2R))
    return s/1e6

def ayanamsa(jd, method=0):
    T = t_cent(jd)
    prec = (5028.796195*T + 1.1054348*T*T) / 3600.0
    base = 23.85306 if method == 0 else 24.7405   # Lahiri / Fagan-Bradley at J2000
    return base + prec

def elong(jd): return n360(moon_lon(jd) - sun_lon(jd))
def sun_sid(jd, m=0): return n360(sun_lon(jd) - ayanamsa(jd, m))
def moon_sid(jd, m=0): return n360(moon_lon(jd) - ayanamsa(jd, m))

def solve_elong(target, guess):
    jd = guess
    for _ in range(60):
        diff = ((target - elong(jd) + 180.0) % 360.0) - 180.0
        jd += diff / 12.19
        if abs(diff) < 1e-8: break
    return jd

def prev_new_moon(jd):
    e = elong(jd)
    n = solve_elong(0.0, jd - e/12.19)
    if n > jd: n = solve_elong(0.0, n - 29.53)
    return n

def next_new_moon(n): return solve_elong(0.0, n + 29.53)

def solve_sun_sid(target, guess, m=0):
    jd = guess
    for _ in range(60):
        diff = ((target - sun_sid(jd, m) + 180.0) % 360.0) - 180.0
        jd += diff / 0.9856
        if abs(diff) < 1e-8: break
    return jd

def gmst(jd):
    T = (jd - J2000)/36525.0
    return n360(280.46061837 + 360.98564736629*(jd - J2000) + 0.000387933*T*T - T**3/38710000.0)

def ecl_to_eq(lon, lat, T):
    eps = (23.4392911 - 0.0130042*T) * D2R
    l, b = lon*D2R, lat*D2R
    ra = math.atan2(math.sin(l)*math.cos(eps) - math.tan(b)*math.sin(eps), math.cos(l))
    dec = math.asin(math.sin(b)*math.cos(eps) + math.cos(b)*math.sin(eps)*math.sin(l))
    return ra/D2R, dec/D2R

def altitude(jd, lat, lon, moon):
    T = t_cent(jd)
    if moon: ra, dec = ecl_to_eq(moon_lon(jd), moon_lat(jd), T)
    else: ra, dec = ecl_to_eq(sun_lon(jd), 0.0, T)
    H = (gmst(jd) + lon - ra) * D2R
    p, d = lat*D2R, dec*D2R
    return math.asin(math.sin(p)*math.sin(d) + math.cos(p)*math.cos(d)*math.cos(H)) / D2R

def rise_set(start, lat, lon, moon, rising):
    h0 = 0.125 if moon else -0.8333
    step = 1/72.0
    f0 = altitude(start, lat, lon, moon) - h0
    t = start
    for _ in range(72):
        t1 = t + step
        f1 = altitude(t1, lat, lon, moon) - h0
        if (rising and f0 < 0 <= f1) or ((not rising) and f0 >= 0 > f1):
            a, b = t, t1
            for _ in range(40):
                mid = (a+b)/2
                fm = altitude(mid, lat, lon, moon) - h0
                if (fm >= 0) == (f1 >= 0): b = mid
                else: a = mid
            return (a+b)/2
        t, f0 = t1, f1
    return None

EPOCH_JD = 2440587.5
class Place:
    def __init__(self, name, lat, lon, tz): self.name, self.lat, self.lon, self.tz = name, lat, lon, tz
KOLKATA = Place("Kolkata", 22.5726, 88.3639, 5.5)

class Engine:
    def __init__(self, place=KOLKATA, method=0):
        self.p, self.m = place, method
        self.sr, self.ss = {}, {}
    def midnight(self, e): return EPOCH_JD + e - self.p.tz/24.0
    def sunrise(self, e):
        if e not in self.sr: self.sr[e] = rise_set(self.midnight(e), self.p.lat, self.p.lon, False, True)
        return self.sr[e]
    def sunset(self, e):
        if e not in self.ss: self.ss[e] = rise_set(self.midnight(e), self.p.lat, self.p.lon, False, False)
        return self.ss[e]
    def epoch_day(self, jd): return math.floor(jd - EPOCH_JD + self.p.tz/24.0)
    def rule_time(self, e, rule):
        sr = self.sunrise(e); ss = self.sunset(e)
        if sr is None or ss is None: return self.midnight(e) + 0.5
        dl = ss - sr
        if rule == 'SUNRISE': return sr
        if rule == 'MORNING': return sr + 0.3*dl
        if rule == 'MIDDAY': return sr + 0.5*dl
        if rule == 'AFTERNOON': return sr + 0.7*dl
        if rule == 'PRADOSH': return ss + 72/1440.0
        if rule == 'NIGHT':
            sr2 = self.sunrise(e+1)
            if sr2 is None: sr2 = sr + 1
            return (ss + sr2)/2
        raise ValueError(rule)
    def tithi_span(self, t, nm):
        ts = solve_elong(((t-1)*12) % 360, nm + (t-1)*12/12.19)
        te = solve_elong((t*12) % 360, ts + 1.0)
        return ts, te
    def resolve(self, ts, te, rule):
        chain = [rule] if rule == 'SUNRISE' else [rule, 'SUNRISE']
        for r in chain:
            for e in range(self.epoch_day(ts) - 1, self.epoch_day(te) + 1):
                rt = self.rule_time(e, r)
                if ts <= rt < te: return e
        return self.epoch_day(ts)
    def lunations(self, y):
        jd0 = EPOCH_JD + (datetime.date(y-1, 12, 1).toordinal() - 719163)
        n0 = prev_new_moon(jd0)
        out = []
        end = EPOCH_JD + (datetime.date(y+1, 2, 15).toordinal() - 719163)
        while n0 < end:
            n1 = next_new_moon(n0)
            r0 = int(sun_sid(n0, self.m)//30); r1 = int(sun_sid(n1, self.m)//30)
            out.append((n0, n1, (r0+1) % 12, r0 == r1))
            n0 = n1
        return out

FEST = [  # key, lunar month(amanta, Chaitra=0), tithi(1..30), rule
 ("RAM_NAVAMI",0,9,'MIDDAY'),("AKSHAYA",1,3,'MORNING'),("BUDDHA",1,15,'SUNRISE'),
 ("RATH",3,2,'SUNRISE'),("GURU_PURNIMA",3,15,'SUNRISE'),("RAKHI",4,15,'AFTERNOON'),
 ("JANMASHTAMI",4,23,'NIGHT'),("GANESH",5,4,'MIDDAY'),("MAHALAYA",5,30,'SUNRISE'),
 ("SHASHTHI",6,6,'SUNRISE'),("SAPTAMI",6,7,'SUNRISE'),("ASHTAMI",6,8,'SUNRISE'),
 ("NAVAMI",6,9,'SUNRISE'),("DASHAMI",6,10,'AFTERNOON'),("LAKSHMI",6,15,'NIGHT'),
 ("KALI",6,30,'NIGHT'),("DIWALI",6,30,'PRADOSH'),("JAGADDHATRI",7,9,'SUNRISE'),
 ("BHAI_PHONTA",7,2,'AFTERNOON'),("SARASWATI",10,5,'MORNING'),("SHIVARATRI",10,29,'NIGHT'),
 ("DOL",11,15,'SUNRISE'),
]

def festivals(eng, y):
    res = {}
    for n0, n1, mi, adhika in eng.lunations(y):
        if adhika: continue
        for key, m, t, rule in FEST:
            if m != mi: continue
            ts, te = eng.tithi_span(t, n0)
            e = eng.resolve(ts, te, rule)
            d = datetime.date.fromordinal(e + 719163)
            if d.year == y: res[key] = d
    return res

# --- Bengali (West Bengal) ---
def sankranti_date(y, k, eng_m=0):
    guess = EPOCH_JD + (datetime.date(y, 4, 14).toordinal() - 719163) + k*30.4368
    jd = solve_sun_sid(30.0*k, guess, eng_m)
    e = math.floor(jd - EPOCH_JD + 5.5/24.0)
    return e, jd

def bengali_starts(y):
    """month starts (epoch days) for Bengali year beginning in Gregorian y"""
    return [sankranti_date(y, k)[0] + 1 for k in range(12)] + [sankranti_date(y+1, 0)[0] + 1]



# ---- Validation against published dates (West Bengal / Kolkata) ----
import datetime
REF = {
 2022: dict(MAHALAYA='2022-09-25',SHASHTHI='2022-10-01',DASHAMI='2022-10-05',LAKSHMI='2022-10-09',KALI='2022-10-24',JAGADDHATRI='2022-11-02',SARASWATI='2022-02-05',SHIVARATRI='2022-03-01',DOL='2022-03-18',RATH='2022-07-01'),
 2023: dict(MAHALAYA='2023-10-14',SHASHTHI='2023-10-20',DASHAMI='2023-10-24',LAKSHMI='2023-10-28',KALI='2023-11-12',JAGADDHATRI='2023-11-21',SARASWATI='2023-01-26',SHIVARATRI='2023-02-18',DOL='2023-03-07',RATH='2023-06-20',AKSHAYA='2023-04-22',JANMASHTAMI='2023-09-06'),
 2024: dict(MAHALAYA='2024-10-02',SHASHTHI='2024-10-09',DASHAMI='2024-10-12',LAKSHMI='2024-10-16',KALI='2024-10-31',JAGADDHATRI='2024-11-10',SARASWATI='2024-02-14',SHIVARATRI='2024-03-08',DOL='2024-03-25',RATH='2024-07-07',AKSHAYA='2024-05-10',JANMASHTAMI='2024-08-26',BHAI_PHONTA='2024-11-03',GANESH='2024-09-07',RAKHI='2024-08-19',RAM_NAVAMI='2024-04-17',BUDDHA='2024-05-23'),
 2025: dict(SARASWATI='2025-02-02',SHIVARATRI='2025-02-26',DOL='2025-03-14',RATH='2025-06-27',AKSHAYA='2025-04-30',JANMASHTAMI='2025-08-16',SHASHTHI='2025-09-28',DASHAMI='2025-10-02',KALI='2025-10-20',LAKSHMI='2025-10-06',MAHALAYA='2025-09-21'),
}
ok = bad = 0
for y, ex in REF.items():
    f = festivals(Engine(), y)
    for k, v in ex.items():
        if str(f.get(k)) == v: ok += 1
        else:
            bad += 1; print("DIFF", y, k, "engine", f.get(k), "reference", v)
print(f"Festival dates matching reference: {ok}/{ok+bad}")
# Bengali new year (West Bengal rule): Poila Boishakh
d = lambda e: datetime.date.fromordinal(e + 719163)
for y, exp in ((2022,'2022-04-15'),(2023,'2023-04-15'),(2024,'2024-04-14'),(2025,'2025-04-15')):
    got = str(d(bengali_starts(y)[0])); print("Poila Boishakh", y, got, "OK" if got == exp else "DIFF (expected "+exp+")")
# lunation sanity: new moon 2024-10-02 18:49 UTC
n = prev_new_moon(EPOCH_JD + datetime.date(2024,10,5).toordinal() - 719163)
print("New moon:", (datetime.datetime(1970,1,1)+datetime.timedelta(days=n-EPOCH_JD)).strftime('%Y-%m-%d %H:%M UTC'), "(published 2024-10-02 18:49 UTC)")
import sys
sys.exit(0 if bad == 0 else 1)
