import {Box, Button, Container, Stack, Typography} from "@mui/material";


const Footer = () => {
    return (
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
    );
}

export default Footer;
