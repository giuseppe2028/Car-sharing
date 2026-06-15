import React from "react";
import { Button, ButtonProps as MuiButtonProps } from "@mui/material";

type CustomVariant = "textButton" | "confirm" | "delete";

interface ButtonProps extends Omit<MuiButtonProps, "variant"> {
    customVariant?: CustomVariant;
}

const variantStyles: Record<CustomVariant, { bgcolor: string; color: string }> = {
    textButton: {
        bgcolor: "transparent",
        color: "#acaeff", // blu primario
    },
    confirm: {
        bgcolor: "#6b6dc9", // verde
        color: "#fff",
    },
    delete: {
        bgcolor: "#f44336", // rosso
        color: "#fff",
    },
};

export const NewButton: React.FC<ButtonProps> = ({
                                                     customVariant = "textButton",
                                                     children,
                                                    onClick,
                                                     sx,
                                                     ...rest
                                                 }) => {
    const styles = variantStyles[customVariant];

    return (
        <Button
            type={rest.type || "button"}
            onClick={onClick}
            {...rest}
            sx={{
                paddingX: 4,
                backgroundColor: styles.bgcolor,
                color: styles.color,
                textTransform: "none",
                "&:hover": {
                    opacity: 0.9,
                },
                ...sx, // permette override
            }}
        >
            {children}
        </Button>
    );
};
