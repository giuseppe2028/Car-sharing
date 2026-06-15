import {useMemo, useState, useEffect} from "react";
import {
    Box,
    Container,
    Typography,
    Button,
    Chip,
    Card,
    CardMedia,
    CardContent,
    Stack,
} from "@mui/material";
import LocalGasStationIcon from "@mui/icons-material/LocalGasStation";
import DriveEtaIcon from "@mui/icons-material/DriveEta";
import StarIcon from "@mui/icons-material/Star";
import ShieldIcon from "@mui/icons-material/Shield";
import CreditCardIcon from "@mui/icons-material/CreditCard";
import SupportAgentIcon from "@mui/icons-material/SupportAgent";
import Header from "../components/Header.tsx";
import SearchRoundedIcon from "@mui/icons-material/SearchRounded";
import VerifiedUserRoundedIcon from "@mui/icons-material/VerifiedUserRounded";
import KeyRoundedIcon from "@mui/icons-material/KeyRounded";
import {useNavigate} from "react-router-dom";

// -------------------- Types --------------------
interface CarItem {
    id: string;
    name: string;
    brand: string;
    image: string;
    pricePerDay: number;
    fuel: "Benzina" | "Diesel" | "Ibrida" | "Elettrica";
    transmission: "Manuale" | "Automatica";
    seats: number;
    rating: number; // 0..5
}

// -------------------- Mock data --------------------
const CARS: CarItem[] = [
    {
        id: "1",
        name: "500",
        brand: "Fiat",
        image:
            "https://images.unsplash.com/photo-1552519507-da3b142c6e3d?q=80&w=1600&auto=format&fit=crop",
        pricePerDay: 39,
        fuel: "Benzina",
        transmission: "Manuale",
        seats: 4,
        rating: 4.5,
    },
    {
        id: "2",
        name: "Golf",
        brand: "Volkswagen",
        image:
            "https://images.unsplash.com/photo-1525609004556-c46c7d6cf023?q=80&w=1600&auto=format&fit=crop",
        pricePerDay: 59,
        fuel: "Diesel",
        transmission: "Automatica",
        seats: 5,
        rating: 4.7,
    },
    {
        id: "3",
        name: "Model 3",
        brand: "Tesla",
        image:
            "https://images.unsplash.com/photo-1552519507-da3b142c6e3d?q=80&w=1600&auto=format&fit=crop",
        pricePerDay: 99,
        fuel: "Elettrica",
        transmission: "Automatica",
        seats: 5,
        rating: 4.9,
    },
];

const Typewriter = ({
                        words,
                        speed = 80,
                        pause = 1200,
                    }: { words: string[]; speed?: number; pause?: number }) => {
    const [text, setText] = useState("");
    const [dir, setDir] = useState<"typing" | "deleting">("typing");
    const [w, setW] = useState(0);

    useEffect(() => {
        let t: number;
        if (dir === "typing") {
            if (text.length < words[w].length) {
                t = window.setTimeout(
                    () => setText(words[w].slice(0, text.length + 1)),
                    speed
                );
            } else {
                t = window.setTimeout(() => setDir("deleting"), pause);
            }
        } else {
            if (text.length > 0) {
                t = window.setTimeout(
                    () => setText(words[w].slice(0, text.length - 1)),
                    speed / 1.3
                );
            } else {
                setDir("typing");
                setW((w + 1) % words.length);
            }
        }
        return () => clearTimeout(t);
    }, [text, dir, w, words, speed, pause]);

    return (
        <Box component="span" sx={{position: "relative", display: "inline-flex", alignItems: "center",}}>
            <Box component="span" sx={{color: "#a5b4fc", fontWeight: 900}}>{text}</Box>
            <Box component="span"
                 sx={{
                     width: 10, height: 36, ml: 0.5, bgcolor: "rgba(255,255,255,.9)",
                     borderRadius: "2px", animation: "blink .9s step-end infinite",
                     "@keyframes blink": {"0%,100%": {opacity: 0}, "50%": {opacity: 1}},
                 }}
            />
        </Box>
    );
};

// -------------------- Small components --------------------
const StarRating = ({value}: { value: number }) => {
    const full = Math.floor(value);
    const half = value - full >= 0.5;
    return (
        <Stack direction="row" spacing={0.5} alignItems="center">
            {Array.from({length: 5}).map((_, i) => (
                <StarIcon
                    key={i}
                    sx={{
                        fontSize: 18,
                        color: i < full || (i === full && half) ? "#FACC15" : "#94a3b8",
                    }}
                />
            ))}
            <Typography variant="caption" sx={{color: "white", ml: 0.5}}>
                {value.toFixed(1)}
            </Typography>
        </Stack>
    );
};

const CarCard = ({car}: { car: CarItem; onSelect?: (c: CarItem) => void }) => (
    <Card
        sx={{
            height: "100%",
            borderRadius: 3,
            color: "white",
            bgcolor: "rgba(255,255,255,0.1)",
            background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
            border: "4px solid rgba(255,255,255,0.25)",
            boxShadow: "0 10px 30px rgba(0,0,0,0.25)",
            transition: "transform .3s ease, box-shadow .3s ease",
            '&:hover': {transform: 'translateY(-6px)', boxShadow: '0 18px 50px rgba(0,0,0,.45)'}
        }}
    >
        <Box sx={{position: "relative"}}>
            <CardMedia component="img" height="180" image={car.image} alt={`${car.brand} ${car.name}`}/>
            <Chip
                icon={<ShieldIcon color={"inherit"}/>}
                label="Assicurazione inclusa"
                size="small"
                sx={{
                    position: "absolute",
                    top: 12,
                    left: 12,
                    bgcolor: "rgba(16,185,129,.9)",
                    color: "#0b1220",
                    fontWeight: 700,
                }}
            />
        </Box>
        <CardContent>
            <Stack direction="row" justifyContent="space-between" alignItems="flex-start">
                <Box>
                    <Typography variant="h6" sx={{fontWeight: 700}}>
                        {car.brand} {car.name}
                    </Typography>
                    <StarRating value={car.rating}/>
                </Box>
                <Box textAlign="right">
                    <Typography variant="body2" color="white">
                        da
                    </Typography>
                    <Typography color="white" variant="h5" sx={{fontWeight: 800}}>€{car.pricePerDay}</Typography>
                    <Typography color="white" variant="caption">/ giorno</Typography>
                </Box>
            </Stack>

            {/* chips row */}
            <Box sx={{display: 'flex', flexWrap: 'wrap', gap: 1, mt: 1, color: "white"}}>
                <Chip size="small" color={"success"} icon={<LocalGasStationIcon/>} label={car.fuel}
                      sx={{color: "white"}}/>
                <Chip size="small" color={"success"} icon={<DriveEtaIcon/>} label={car.transmission}
                      sx={{color: "white"}}/>
                <Chip size="small" color={"success"} icon={<DriveEtaIcon/>} label={`${car.seats} posti`}
                      sx={{color: "white"}}/>
            </Box>

            {/*        <Button
                fullWidth
                variant="contained"
                endIcon={<ArrowForwardIcon/>}
                onClick={() => onSelect?.(car)}
                sx={{mt: 2, borderRadius: 2, py: 1.2, fontWeight: 700}}
            >
                Prenota ora
            </Button>*/}
        </CardContent>
    </Card>
);

// -------------------- Page --------------------
function Home() {
    const featured = useMemo(() => CARS.slice(0, 3), []);
    const navigate = useNavigate();


    const onSelectCar = (c: CarItem) => alert(`Selezionata: ${c.brand} ${c.name}`);

    return (
        <Box sx={{
            background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
            color: "#e2e8f0",
            minHeight: "100vh",
            width: "100%"
        }}>
            <Header/>
            {/* HERO */}
            <Box
                sx={{
                    position: "relative",
                    pt: {xs: 10, md: 14},
                    pb: {xs: 8, md: 12},

                }}
            >
                <Container>
                    <Stack alignItems="center" spacing={3} textAlign="center">

                        <Typography variant="h2" sx={{fontWeight: 900, lineHeight: 1.2, fontSize: {xs: 34, md: 54}}}>
                            Noleggia l'auto perfetta in <Typewriter
                            words={["pochi minuti", "pochi click", "pochi step"]}/>
                        </Typography>
                        <Typography variant="h6" color="rgba(226,232,240,.8)" sx={{maxWidth: 820}}>
                            Confronta modelli, prezzi e disponibilità in tempo reale.
                        </Typography>

                        <Chip
                            icon={<ShieldIcon/>}
                            label="Cancellazione gratuita fino a 24h"
                            sx={{
                                px: 1,
                                bgcolor: "rgba(16,185,129,.12)",
                                color: "#86efac",
                                border: "1px solid rgba(16,185,129,.25)",
                            }}
                        />


                        {/*
                         BENEFITS (CSS Grid)
*/}
                        <Box sx={{
                            mt: 1,
                            width: '100%',
                            maxWidth: 980,
                            display: 'grid',
                            gap: 16,
                            gridTemplateColumns: {xs: '1fr', md: 'repeat(3, 1fr)'}
                        }}>
                            {[
                                {
                                    icon: <CreditCardIcon/>,
                                    title: "Pagamento sicuro",
                                    desc: "Paga con qualsiasi banca grazie a Paypal."
                                },
                                {
                                    icon: <ShieldIcon/>,
                                    title: "Prezzo garantito",
                                    desc: "Offriamo prezzi vantaggiosi per noleggi mensili."
                                },
                                {
                                    icon: <SupportAgentIcon/>,
                                    title: "Supporto 24/7",
                                    desc: "Siamo qui per aiutarti in ogni fase del viaggio."
                                },
                            ].map((b) => (
                                <Box key={b.title} sx={{
                                    p: 2.5,
                                    borderRadius: 2,
                                    border: "1px solid rgba(148,163,184,.15)",
                                    bgcolor: "rgba(255,255,255,.16)"
                                }}>
                                    <Stack direction="row" spacing={1.2} alignItems="center" sx={{color: "#86efac"}}>
                                        {b.icon}
                                        <Typography fontWeight={700} color="#86efac">
                                            {b.title}
                                        </Typography>
                                    </Stack>
                                    <Typography variant="body2" color="rgba(226,232,240,.8)" sx={{mt: 0.5}}>
                                        {b.desc}
                                    </Typography>
                                </Box>
                            ))}
                        </Box>

                    </Stack>
                </Container>
            </Box>

            {/* FEATURED */}
            <Box sx={{bgcolor: "#0b0a13", width: "100%", position: "relative"}}>
                <Box
                    sx={{
                        position: "absolute",
                        inset: 0,
                        pointerEvents: "none",
                        background:
                            "radial-gradient(600px 180px at 20% -40px, rgba(99,102,241,.25), transparent 70%)," +
                            "radial-gradient(500px 200px at 80% -20px, rgba(236,72,153,.18), transparent 70%)",
                    }}
                /> <Container maxWidth="lg" sx={{py: 6}}>
                <Stack direction="row" justifyContent="space-between" alignItems="center" sx={{mb: 2}}>
                    <Typography variant="h4" sx={{fontWeight: 800}}>Auto in evidenza</Typography>
                    <Button
                        variant="text"
                        sx={{
                            textTransform: "none",
                            backgroundColor: "#421d57",
                            color: "white",
                            "&:hover": {color: "#c7d2fe"}
                        }}
                        onClick={() => navigate("/car-catalogue")}
                    >
                        Consulta il catalogo
                    </Button> </Stack>

                <Box sx={{
                    display: 'grid',
                    gap: 24,
                    marginTop: 6,
                    marginBottom: 4,
                    gridTemplateColumns: {xs: '1fr', sm: 'repeat(2, 1fr)', md: 'repeat(3, 1fr)'}
                }}>
                    {featured.map((c) => (
                        <CarCard key={c.id} car={c} onSelect={onSelectCar}/>
                    ))}
                </Box>
            </Container>
            </Box>

            {/* HOW IT WORKS */}


            {/* HOW IT WORKS */}
            <Box sx={{borderTop: "1px solid rgba(148,163,184,.15)", bgcolor: "rgba(255,255,255,.02)"}}>
                <Container maxWidth="lg" sx={{py: 8}}>
                    <Typography variant="h4" align="center" sx={{fontWeight: 800}}>
                        Come funziona
                    </Typography>


                    {/* timeline line (desktop) */}
                    <Box sx={{position: 'relative', mt: 4}}>
                        <Box sx={{
                            display: {xs: 'none', md: 'block'},
                            position: 'absolute',
                            top: 52,
                            left: 0,
                            right: 0,
                            height: 2,
                            bgcolor: 'rgba(148,163,184,.25)'
                        }}/>


                        <Box sx={{
                            display: 'grid',
                            gap: 24,
                            gridTemplateColumns: {xs: '1fr', md: 'repeat(3, 1fr)'}
                        }}>
                            {[
                                {
                                    icon: <SearchRoundedIcon/>,
                                    title: "Scegli l'auto",
                                    desc: "Filtra per città, date, prezzo e caratteristiche."
                                },
                                {
                                    icon: <VerifiedUserRoundedIcon/>,
                                    title: "Prenota",
                                    desc: "Conferma in pochi click e ricevi la conferma via email."
                                },
                                {
                                    icon: <KeyRoundedIcon/>,
                                    title: "Ritira e parti",
                                    desc: "Mostra il documento, firma e sei pronto a viaggiare."
                                },
                            ].map((s, i) => (
                                <Box
                                    key={s.title}
                                    sx={{
                                        p: 3,
                                        borderRadius: 3,
                                        border: '1px solid rgba(148,163,184,.18)',
                                        bgcolor: 'rgba(255,255,255,.05)',
                                        backdropFilter: 'blur(8px)',
                                        boxShadow: '0 10px 30px rgba(0,0,0,.18)',
                                        position: 'relative',
                                        transform: 'translateY(8px)',
                                        opacity: 0,
                                        transition: 'transform .25s ease, box-shadow .25s ease',
                                        animation: `fadeUp .6s ${i * 0.1}s ease-out forwards`,
                                        '&:hover': {
                                            transform: 'translateY(-4px)',
                                            boxShadow: '0 16px 44px rgba(0,0,0,.28)'
                                        },
                                        '@keyframes fadeUp': {to: {transform: 'translateY(0)', opacity: 1}}
                                    }}
                                >
                                    {/* step number */}
                                    <Box sx={{
                                        position: 'absolute',
                                        top: -22,
                                        left: {xs: 20, md: '50%'},
                                        transform: {xs: 'none', md: 'translateX(-50%)'},
                                        width: 44,
                                        height: 44,
                                        borderRadius: '50%',
                                        display: 'grid',
                                        placeItems: 'center',
                                        background: 'linear-gradient(135deg,#6366f1,#8b5cf6)',
                                        color: '#0b1220',
                                        fontWeight: 800,
                                        border: '2px solid rgba(255,255,255,.55)'
                                    }}>{i + 1}</Box>


                                    <Stack spacing={1.2} alignItems="center" textAlign="center" sx={{mt: 2}}>
                                        <Box sx={{
                                            width: 56,
                                            height: 56,
                                            borderRadius: '50%',
                                            display: 'grid',
                                            placeItems: 'center',
                                            background: 'rgba(99,102,241,.15)',
                                            border: '1px solid rgba(148,163,184,.25)'
                                        }}>
                                            {s.icon}
                                        </Box>
                                        <Typography variant="h6" sx={{fontWeight: 800}}>{s.title}</Typography>
                                        <Typography variant="body2" color="text.secondary">{s.desc}</Typography>
                                    </Stack>
                                </Box>
                            ))}
                        </Box>
                    </Box>
                </Container>
            </Box>

            {/* CTA */}
            <Box sx={{bgcolor: "#130d1c", width: "100%"}}>


                <Container sx={{py: 8, textAlign: "center",}}>
                    <Typography variant="h4" sx={{fontWeight: 900, color: "white"}}>
                        Pronto a partire?
                    </Typography>
                    <Typography sx={{color: "white", maxWidth: 720, mx: "auto", mt: 1}}>
                        Trova l'auto giusta al prezzo giusto. Nessuna sorpresa, solo viaggi memorabili.
                    </Typography>
                    <Stack direction="row" spacing={2} justifyContent="center" sx={{mt: 3, flexWrap: 'wrap'}}>
                        <Button
                            variant="contained"
                            sx={{
                                borderRadius: 2, px: 3, py: 1.2,
                                background: "linear-gradient(135deg,#6366f1,#8b5cf6)",
                                boxShadow: "0 8px 30px rgba(99,102,241,.35)",
                                "&:hover": {
                                    background: "linear-gradient(135deg,#5457ee,#7c4df2)",
                                    boxShadow: "0 10px 40px rgba(99,102,241,.45)",
                                },
                            }}
                            onClick={() => navigate("/car-catalogue")}

                        >
                            Inizia la ricerca
                        </Button>
                        <Button variant="outlined" sx={{
                            borderRadius: 2,
                            px: 3,
                            py: 1.2,
                            bgcolor: "#421d57",
                            borderColor: "#421d57",
                            color: "white"
                        }} onClick={() => navigate("/contacts")}
                        >
                            Contattaci
                        </Button>
                    </Stack>
                </Container>
            </Box>

            {/* FOOTER */}

            <Box sx={{bgcolor: "black", width: "100%"}}>

                <Container maxWidth="lg" sx={{py: 4}}>
                    <Stack direction={{xs: "column", md: "row"}} justifyContent="space-between" spacing={2}>
                        <Typography variant="body2" color="white">
                            © {new Date().getFullYear()} EasyDrive S.r.l. Tutti i diritti riservati.
                        </Typography>
                        <Stack direction="row" spacing={3}>
                            <Button variant="text" sx={{textTransform: "none", color: "white"}}>Termini</Button>
                            <Button variant="text" sx={{textTransform: "none", color: "white"}}>Privacy</Button>
                            <Button variant="text" sx={{textTransform: "none", color: "white"}}>Assistenza</Button>
                        </Stack>
                    </Stack>
                </Container>
            </Box>

        </Box>
    );
}

export default Home;
