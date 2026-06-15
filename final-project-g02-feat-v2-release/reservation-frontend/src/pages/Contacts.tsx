import {
    Box,
    Container,
    Typography,
    Avatar,
    Card,
    CardContent,
    Stack,
    Button,
} from "@mui/material";
import Header from "../components/Header";
import LinkedInIcon from "@mui/icons-material/LinkedIn";
import EmailIcon from "@mui/icons-material/Email";
import SchoolIcon from "@mui/icons-material/School";

export default function Contacts() {
    const members = [
        { name: "Stefano Galanti", role: "Software Engineer", img: "/avatars/user1.png" },
        { name: "Giuseppe Barone", role: "Backend Developer", img: "/avatars/user2.png" },
        { name: "Francesco Chiaia", role: "Frontend Developer", img: "/avatars/user3.png" },
        { name: "Mina Nikolova", role: "UI/UX Designer", img: "/avatars/user4.png" },
    ];

    return (
        <Box
            sx={{
                minHeight: "100vh",
                background: "linear-gradient(135deg, #1e1b4b 0%, #312e81 50%, #581c87 100%)",
                color: "white",
            }}
        >
            <Header />

            <Container maxWidth="lg" sx={{ py: 10, textAlign: "center" }}>
                <Typography variant="h3" sx={{ fontWeight: 900, mb: 2 }}>
                    Contattaci
                </Typography>
                <Typography variant="h6" sx={{ color: "rgba(255,255,255,0.7)", mb: 6 }}>
                    Un progetto realizzato da studenti del Politecnico di Torino
                </Typography>

                <Stack
                    direction="row"
                    justifyContent="center"
                    flexWrap="wrap"
                    gap={4}
                >
                    {members.map((m) => (
                        <Card
                            key={m.name}
                            sx={{
                                width: 250,
                                borderRadius: 4,
                                textAlign: "center",
                                background: "rgba(255,255,255,0.08)",
                                backdropFilter: "blur(16px)",
                                boxShadow: "0 10px 30px rgba(0,0,0,.3)",
                                transition: "all .3s ease",
                                "&:hover": {
                                    transform: "translateY(-6px)",
                                    boxShadow: "0 16px 40px rgba(0,0,0,.45)",
                                },
                            }}
                        >
                            <CardContent>
                                <Avatar
                                    src={m.img}
                                    alt={m.name}
                                    sx={{
                                        width: 96,
                                        height: 96,
                                        mx: "auto",
                                        mb: 2,
                                        border: "3px solid rgba(255,255,255,.25)",
                                    }}
                                />
                                <Typography variant="h6" sx={{ fontWeight: 700 }}>
                                    {m.name}
                                </Typography>
                                <Typography
                                    variant="body2"
                                    sx={{ color: "rgba(255,255,255,0.7)", mb: 2 }}
                                >
                                    {m.role}
                                </Typography>

                                <Stack direction="row" spacing={2} justifyContent="center">
                                    <Button
                                        size="small"
                                        sx={{
                                            minWidth: 0,
                                            color: "white",
                                            "&:hover": { color: "#a78bfa" },
                                        }}
                                    >
                                        <LinkedInIcon />
                                    </Button>
                                    <Button
                                        size="small"
                                        sx={{
                                            minWidth: 0,
                                            color: "white",
                                            "&:hover": { color: "#a78bfa" },
                                        }}
                                    >
                                        <EmailIcon />
                                    </Button>
                                </Stack>
                            </CardContent>
                        </Card>
                    ))}
                </Stack>

                <Stack alignItems="center" spacing={3} sx={{ mt: 8 }}>
                    <SchoolIcon sx={{ fontSize: 40, color: "#a78bfa" }} />
                    <Typography variant="body1" sx={{ color: "rgba(255,255,255,0.8)" }}>
                        Progetto realizzato nell’ambito del corso di Web Applications II – Politecnico di Torino
                    </Typography>
                </Stack>
            </Container>
        </Box>
    );
}
